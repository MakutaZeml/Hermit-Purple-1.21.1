package com.zeml.ripplez_hp.core.packets.server;

import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.zeml.ripplez_hp.core.HermitPackets;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.GrappleBlockAbility;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;


public record SomeHowSyncEndPosPacket(int entityID, int actionID, Vec3 endPos) implements CustomPacketPayload {
//I REALLY HATE SYNC PROBLEMS!!!

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return type;
    }


    private static CustomPacketPayload.Type<SomeHowSyncEndPosPacket> type;

    public static class Handler implements HermitPackets.PacketOGHandler<SomeHowSyncEndPosPacket> {

        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }

        @Override
        public Type<SomeHowSyncEndPosPacket> type() {
            return type;
        }


        @Override
        public void encode(SomeHowSyncEndPosPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeInt(packet.entityID);
            buf.writeInt(packet.actionID);
            buf.writeVec3(packet.endPos);
        }

        @Override
        public SomeHowSyncEndPosPacket decode(RegistryFriendlyByteBuf buf) {
            return new SomeHowSyncEndPosPacket(buf.readInt(), buf.readInt(), buf.readVec3());
        }

        @Override
        public void handle(SomeHowSyncEndPosPacket payload, IPayloadContext context) {
            Entity entity = ClientProxy.getEntityById(payload.entityID);
            if (entity instanceof LivingEntity living) {
                EntityActionInstance action = LivingComponentAction.getCurEntityAction(living);
                if (action instanceof GrappleBlockAbility.GrapplingBlock grapplingBlock && action.id == payload.actionID) {
                    grapplingBlock.endPos = payload.endPos;
                }
            }

        }
    }

}