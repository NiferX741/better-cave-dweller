package de.cadentem.cave_dweller.entities;

import de.cadentem.cave_dweller.config.ServerConfig;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerBreakDoorGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerBreakInvisGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerChaseGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerFleeGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerStareGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerStrollGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerTargetSeesMeGoal;
import de.cadentem.cave_dweller.entities.goals.CaveDwellerTargetTooCloseGoal;
import de.cadentem.cave_dweller.entities.goals.CustomHurtByTargetGoal;
import de.cadentem.cave_dweller.entities.goals.Roll;
import de.cadentem.cave_dweller.network.CaveSound;
import de.cadentem.cave_dweller.network.NetworkHandler;
import de.cadentem.cave_dweller.registry.ModSounds;
import de.cadentem.cave_dweller.util.Utils;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.PacketDistributor;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import java.util.List;

public class CaveDwellerEntity extends MonsterEntity implements IAnimatable {
    private final AnimationFactory factory = GeckoLibUtil.createFactory(this);
    public static final DataParameter<Boolean> FLEEING_ACCESSOR = EntityDataManager.defineId(CaveDwellerEntity.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Boolean> CROUCHING_ACCESSOR = EntityDataManager.defineId(CaveDwellerEntity.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Boolean> CRAWLING_ACCESSOR = EntityDataManager.defineId(CaveDwellerEntity.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Boolean> SPOTTED_ACCESSOR = EntityDataManager.defineId(CaveDwellerEntity.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Boolean> CLIMBING_ACCESSOR = EntityDataManager.defineId(CaveDwellerEntity.class, DataSerializers.BOOLEAN);

    public Roll currentRoll = Roll.STROLL;
    public boolean isFleeing;
    public boolean hasSpawned;
    public boolean pleaseStopMoving;
    public boolean targetIsFacingMe;
    private int ticksTillRemove;
    private int chaseSoundClock;
    private boolean alreadyPlayedFleeSound;
    private boolean alreadyPlayedSpottedSound;
    private boolean startedPlayingChaseSound;
    private boolean alreadyPlayedDeathSound;

    public CaveDwellerEntity(EntityType<? extends CaveDwellerEntity> type, World world) {
        super(type, world);
        this.refreshDimensions();
        this.ticksTillRemove = Utils.secondsToTicks(ServerConfig.TIME_UNTIL_LEAVE.get());
        this.setPathfindingMalus(PathNodeType.UNPASSABLE_RAIL, 0.0F);
        this.maxUpStep = 1.0F;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        this.setAttribute(this.getAttribute(Attributes.MAX_HEALTH), ServerConfig.MAX_HEALTH.get());
        this.setAttribute(this.getAttribute(Attributes.ATTACK_DAMAGE), ServerConfig.ATTACK_DAMAGE.get());
        this.setAttribute(this.getAttribute(Attributes.ATTACK_SPEED), ServerConfig.ATTACK_SPEED.get());
        this.setAttribute(this.getAttribute(Attributes.MOVEMENT_SPEED), ServerConfig.MOVEMENT_SPEED.get());
    }

    private void setAttribute(ModifiableAttributeInstance attribute, double newValue) {
        if (attribute == null) {
            return;
        }
        double baseValue = attribute.getBaseValue();
        float difference = (float) (newValue - baseValue);
        attribute.setBaseValue(newValue);
        if (attribute.getAttribute() == Attributes.MAX_HEALTH) {
            this.setHealth(this.getHealth() + difference);
        } else if (attribute.getAttribute() == Attributes.MOVEMENT_SPEED) {
            this.setSpeed(this.getSpeed() + difference);
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_SPEED, 0.35D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 100.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FLEEING_ACCESSOR, false);
        this.entityData.define(CROUCHING_ACCESSOR, false);
        this.entityData.define(CRAWLING_ACCESSOR, false);
        this.entityData.define(SPOTTED_ACCESSOR, false);
        this.entityData.define(CLIMBING_ACCESSOR, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new CaveDwellerChaseGoal(this, true));
        this.goalSelector.addGoal(1, new CaveDwellerFleeGoal(this, 20.0F, 1.0D));
        this.goalSelector.addGoal(2, new CaveDwellerBreakInvisGoal(this));
        this.goalSelector.addGoal(2, new CaveDwellerStareGoal(this));
        if (ServerConfig.CAN_BREAK_DOOR.get()) {
            this.goalSelector.addGoal(2, new CaveDwellerBreakDoorGoal(this, difficulty -> true));
        }
        this.goalSelector.addGoal(3, new CaveDwellerStrollGoal(this, 0.35D));
        this.targetSelector.addGoal(0, new CustomHurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new CaveDwellerTargetTooCloseGoal(this, 12.0F));
        this.targetSelector.addGoal(2, new CaveDwellerTargetSeesMeGoal(this));
    }

    public void disappear() {
        this.playDisappearSound();
        this.remove();
    }

    public boolean hasSpawned() {
        return this.hasSpawned;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return ServerConfig.ALLOW_RIDING.get() && super.canRide(vehicle);
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return ServerConfig.ALLOW_RIDING.get() && super.startRiding(vehicle, force);
    }

    @Override
    public void tick() {
        this.ticksTillRemove--;
        if (this.ticksTillRemove <= 0) {
            this.disappear();
        }
        if (this.getTarget() != null) {
            this.targetIsFacingMe = this.isLookingAtMe(this.getTarget(), false);
        }
        if (this.level instanceof ServerWorld) {
            boolean aboveSolid = this.level.getBlockState(this.blockPosition().above()).getMaterial().isSolid();
            boolean twoAboveSolid = this.level.getBlockState(this.blockPosition().above(2)).getMaterial().isSolid();
            boolean threeAboveSolid = this.level.getBlockState(this.blockPosition().above(3)).getMaterial().isSolid();
            Direction facing = this.getDirection();
            BlockPos facingPos = this.blockPosition().relative(facing);
            boolean facingSolid = this.level.getBlockState(facingPos).getMaterial().isSolid();
            BlockPos offset = facingSolid ? facingPos.above() : facingPos;
            boolean offsetSolid = this.level.getBlockState(offset).getMaterial().isSolid();
            boolean offsetAboveSolid = this.level.getBlockState(offset.above()).getMaterial().isSolid();
            boolean offsetTwoAboveSolid = this.level.getBlockState(offset.above(2)).getMaterial().isSolid();
            boolean shouldCrouch = twoAboveSolid || !offsetSolid && !offsetAboveSolid && (offsetTwoAboveSolid || facingSolid && threeAboveSolid);
            boolean shouldCrawl = aboveSolid || !offsetSolid && offsetAboveSolid || facingSolid && twoAboveSolid;
            if (this.isAggressive() || this.isFleeing) {
                this.entityData.set(SPOTTED_ACCESSOR, false);
            }
            this.setClimbing(this.horizontalCollision);
            this.entityData.set(CROUCHING_ACCESSOR, shouldCrouch);
            this.setCrawling(shouldCrawl);
        }
        if (this.entityData.get(SPOTTED_ACCESSOR)) {
            this.playSpottedSound();
        }
        this.refreshDimensions();
        this.getNavigation().setSpeedModifier(this.getSpeedModifier());
        super.tick();
    }

    public double getSpeedModifier() {
        return this.isCrawling() ? 0.35D : (this.isCrouching() ? 0.6D : 0.85D);
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        if (this.entityData.get(CRAWLING_ACCESSOR)) {
            return EntitySize.fixed(0.5F, 0.5F);
        }
        if (this.entityData.get(CROUCHING_ACCESSOR)) {
            return EntitySize.fixed(0.5F, 1.7F);
        }
        return super.getDimensions(pose);
    }

    public void reRoll() {
        this.currentRoll = Roll.fromValue(this.random.nextInt(3));
    }

    public void pickRoll(List<Roll> rolls) {
        this.currentRoll = rolls.get(this.random.nextInt(rolls.size()));
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    public boolean isClimbing() {
        if (!ServerConfig.CAN_CLIMB.get()) {
            return false;
        }
        if (this.getTarget() == null || this.isCrawling() || this.isCrouching()) {
            return false;
        }
        return this.entityData.get(CLIMBING_ACCESSOR);
    }

    public void setSpotted(boolean value) {
        this.entityData.set(SPOTTED_ACCESSOR, value);
    }

    public void setClimbing(boolean climbing) {
        this.entityData.set(CLIMBING_ACCESSOR, climbing);
    }

    @Override
    protected PathNavigator createNavigation(World world) {
        return new CaveDwellerNavigation(this, world);
    }

    private <E extends IAnimatable> PlayState predicate(AnimationEvent<E> event) {
        AnimationBuilder builder = new AnimationBuilder();
        boolean aboveSolid = this.level.getBlockState(this.blockPosition().above()).getMaterial().isSolid();
        boolean insideSolid = this.isCrawling() && this.level.getBlockState(this.blockPosition()).getMaterial().isSolid();
        boolean twoAboveSolid = this.level.getBlockState(this.blockPosition().above(2)).getMaterial().isSolid();
        if (aboveSolid || insideSolid) {
            builder.addAnimation("animation.cave_dweller.crawl", ILoopType.EDefaultLoopTypes.LOOP);
        } else if (twoAboveSolid) {
            builder.addAnimation(event.isMoving() ? "animation.cave_dweller.crouch_run_new" : "animation.cave_dweller.crouch_idle", ILoopType.EDefaultLoopTypes.LOOP);
        } else if (this.isAggressive()) {
            builder.addAnimation(event.isMoving() ? "animation.cave_dweller.new_run" : "animation.cave_dweller.run_idle", ILoopType.EDefaultLoopTypes.LOOP);
        } else if (this.entityData.get(FLEEING_ACCESSOR)) {
            builder.addAnimation(event.isMoving() ? "animation.cave_dweller.flee" : "animation.cave_dweller.run_idle", ILoopType.EDefaultLoopTypes.LOOP);
        } else if (this.pleaseStopMoving || this.entityData.get(SPOTTED_ACCESSOR) && !event.isMoving()) {
            builder.addAnimation("animation.cave_dweller.spotted", ILoopType.EDefaultLoopTypes.HOLD_ON_LAST_FRAME);
        } else if (event.isMoving()) {
            builder.addAnimation("animation.cave_dweller.calm_move", ILoopType.EDefaultLoopTypes.LOOP);
        } else {
            builder.addAnimation("animation.cave_dweller.calm_idle", ILoopType.EDefaultLoopTypes.LOOP);
        }
        event.getController().setAnimation(builder);
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<CaveDwellerEntity>(this, "controller", 3.0F, this::predicate));
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        super.playStepSound(pos, state);
        this.playSound(this.chooseStep(), 1.0F, 1.0F);
    }

    private void playBlockPosSound(ResourceLocation sound, float volume, float pitch) {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) this.level;
        int radius = 32;
        double reach = radius * radius;
        for (ServerPlayerEntity player : world.players()) {
            if (player.distanceToSqr(this) <= reach) {
                NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new CaveSound(sound, this.blockPosition(), volume, pitch));
            }
        }
    }

    public void playChaseSound() {
        if (!this.startedPlayingChaseSound && !this.isMoving()) {
            return;
        }
        if (this.chaseSoundClock <= 0) {
            SoundEvent sound;
            switch (this.random.nextInt(4)) {
                case 1:
                    sound = ModSounds.CHASE_2.get();
                    break;
                case 2:
                    sound = ModSounds.CHASE_3.get();
                    break;
                case 3:
                    sound = ModSounds.CHASE_4.get();
                    break;
                default:
                    sound = ModSounds.CHASE_1.get();
                    break;
            }
            this.playSound(sound, 3.0F, 1.0F);
            this.startedPlayingChaseSound = true;
            this.chaseSoundClock = Utils.secondsToTicks(5);
        }
        this.chaseSoundClock--;
    }

    public void playDisappearSound() {
        this.playBlockPosSound(ModSounds.DISAPPEAR.get().getRegistryName(), 3.0F, 1.0F);
    }

    public void playFleeSound() {
        if (this.alreadyPlayedFleeSound) {
            return;
        }
        this.playSound(this.random.nextBoolean() ? ModSounds.FLEE_1.get() : ModSounds.FLEE_2.get(), 3.0F, 1.0F);
        this.alreadyPlayedFleeSound = true;
    }

    private void playSpottedSound() {
        if (!this.alreadyPlayedSpottedSound) {
            this.playSound(ModSounds.SPOTTED.get(), 3.0F, 1.0F);
            this.alreadyPlayedSpottedSound = true;
        }
    }

    private boolean isMoving() {
        Vector3d velocity = this.getDeltaMovement();
        float average = (float) (Math.abs(velocity.x) + Math.abs(velocity.z)) / 2.0F;
        return average > 0.03F;
    }

    private SoundEvent chooseStep() {
        switch (this.random.nextInt(4)) {
            case 1:
                return ModSounds.CHASE_STEP_2.get();
            case 2:
                return ModSounds.CHASE_STEP_3.get();
            case 3:
                return ModSounds.CHASE_STEP_4.get();
            default:
                return ModSounds.CHASE_STEP_1.get();
        }
    }

    private SoundEvent chooseHurtSound() {
        switch (this.random.nextInt(4)) {
            case 1:
                return ModSounds.DWELLER_HURT_2.get();
            case 2:
                return ModSounds.DWELLER_HURT_3.get();
            case 3:
                return ModSounds.DWELLER_HURT_4.get();
            default:
                return ModSounds.DWELLER_HURT_1.get();
        }
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        this.playSound(this.chooseHurtSound(), 2.0F, 1.0F);
    }

    public void setCrawling(boolean shouldCrawl) {
        if (shouldCrawl) {
            this.entityData.set(CROUCHING_ACCESSOR, false);
        }
        this.entityData.set(CRAWLING_ACCESSOR, shouldCrawl);
        this.refreshDimensions();
    }

    public boolean isCrawling() {
        return this.entityData.get(CRAWLING_ACCESSOR);
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!this.alreadyPlayedDeathSound) {
            this.playBlockPosSound(ModSounds.DWELLER_DEATH.get().getRegistryName(), 2.0F, 1.0F);
            this.alreadyPlayedDeathSound = true;
        }
    }

    public boolean isLookingAtMe(Entity target, boolean directlyLooking) {
        if (!Utils.isValidTarget(target)) {
            return false;
        }
        if (target.getEyePosition(1.0F).distanceTo(this.getEyePosition(1.0F)) > ServerConfig.SPOTTING_RANGE.get()) {
            return false;
        }
        Vector3d view = target.getViewVector(1.0F).normalize();
        Vector3d difference = new Vector3d(this.getX() - target.getX(), this.getEyeY() - target.getEyeY(), this.getZ() - target.getZ()).normalize();
        double dot = view.dot(difference);
        if (directlyLooking && target instanceof PlayerEntity) {
            return dot > 0.99D && ((PlayerEntity) target).canSee(this);
        }
        return dot > 0.3D;
    }

    public boolean teleportToTarget() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return false;
        }
        Vector3d away = new Vector3d(this.getX() - target.getX(), this.getY(0.5D) - target.getEyeY(), this.getZ() - target.getZ()).normalize();
        double radius = 16.0D;
        double x = this.getX() + (this.random.nextDouble() - 0.5D) * (radius / 2.0D) - away.x * radius;
        double y = this.getY() + (this.random.nextInt((int) radius) - radius / 2.0D) - away.y * radius;
        double z = this.getZ() + (this.random.nextDouble() - 0.5D) * (radius / 2.0D) - away.z * radius;
        BlockPos.Mutable valid = new BlockPos.Mutable();
        valid.set(x, y, z);
        while (valid.getY() > 0 && !this.level.getBlockState(valid).getMaterial().blocksMotion()) {
            valid.move(Direction.DOWN);
        }
        this.moveTo(valid.getX(), valid.getY(), valid.getZ(), this.yRot, this.xRot);
        this.hurtMarked = true;
        return true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && ServerConfig.CAN_DISABLE_SHIELDS.get() && target instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) target;
            if (player.isBlocking()) {
                player.disableShield(true);
            }
        }
        return hit;
    }

    @Override
    public void travel(Vector3d travelVector) {
        if (this.pleaseStopMoving) {
            this.setDeltaMovement(Vector3d.ZERO);
            return;
        }
        if (this.isInWater()) {
            double bonus = ServerConfig.DEPTH_STRIDER_BONUS.get();
            travelVector = new Vector3d(travelVector.x * bonus, travelVector.y, travelVector.z * bonus);
        }
        super.travel(travelVector);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.chooseHurtSound();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DWELLER_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }
}
