/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package reborncore.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

// collected here, registered in the payload event
public class NetworkManager {
	private static final String PROTOCOL_VERSION = "1";

	private static final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> CLIENTBOUND = new LinkedHashMap<>();
	private static final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> SERVERBOUND = new LinkedHashMap<>();
	private static final Map<CustomPacketPayload.Type<?>, IPayloadHandler<?>> CLIENT_RECEIVERS = new HashMap<>();
	private static final Map<CustomPacketPayload.Type<?>, ServerReceiver<?>> SERVER_RECEIVERS = new HashMap<>();

	public static <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		CLIENTBOUND.put(type, codec);
	}

	public static <T extends CustomPacketPayload> void registerClientReceiver(CustomPacketPayload.Type<T> type, IPayloadHandler<T> receiver) {
		CLIENT_RECEIVERS.put(type, receiver);
	}

	public static <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		SERVERBOUND.put(type, codec);
	}

	public static <T extends CustomPacketPayload> void registerServerReceiver(CustomPacketPayload.Type<T> type, ServerReceiver<T> receiver) {
		SERVER_RECEIVERS.put(type, receiver);
	}

	public static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
		CLIENTBOUND.forEach((type, codec) -> registerClientbound(registrar, type, codec));
		SERVERBOUND.forEach((type, codec) -> registerServerbound(registrar, type, codec));
	}

	@SuppressWarnings("unchecked")
	private static <T extends CustomPacketPayload> void registerClientbound(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, ?> codec) {
		registrar.playToClient(type, (StreamCodec<? super RegistryFriendlyByteBuf, T>) codec, (payload, context) -> {
			IPayloadHandler<T> receiver = (IPayloadHandler<T>) CLIENT_RECEIVERS.get(type);
			if (receiver == null) {
				throw new IllegalStateException("No receiver for " + type.id());
			}
			receiver.handle(payload, context);
		});
	}

	@SuppressWarnings("unchecked")
	private static <T extends CustomPacketPayload> void registerServerbound(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, ?> codec) {
		ServerReceiver<T> receiver = (ServerReceiver<T>) SERVER_RECEIVERS.get(type);
		if (receiver == null) {
			throw new IllegalStateException("No receiver for " + type.id());
		}
		registrar.playToServer(type, (StreamCodec<? super RegistryFriendlyByteBuf, T>) codec, (payload, context) -> receiver.receive(payload, new ServerContext((ServerPlayer) context.player())));
	}

	public static void sendToAll(CustomPacketPayload payload, MinecraftServer server) {
		send(payload, server.getPlayerList().getPlayers());
	}

	public static void sendToPlayer(CustomPacketPayload payload, ServerPlayer serverPlayerEntity) {
		send(payload, Collections.singletonList(serverPlayerEntity));
	}

	public static void sendToWorld(CustomPacketPayload payload, ServerLevel world) {
		send(payload, world.players());
	}


	public static void sendToTracking(CustomPacketPayload payload, BlockEntity blockEntity) {
		send(payload, getTracking((ServerLevel) blockEntity.getLevel(), blockEntity.getBlockPos()));
	}

	public static Collection<ServerPlayer> getTracking(ServerLevel world, BlockPos pos) {
		return world.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false);
	}

	public static void send(CustomPacketPayload payload, Collection<ServerPlayer> players) {
		for (ServerPlayer player : players) {
			PacketDistributor.sendToPlayer(player, payload);
		}
	}

	public record ServerContext(ServerPlayer player) {
	}

	@FunctionalInterface
	public interface ServerReceiver<T extends CustomPacketPayload> {
		void receive(T payload, ServerContext context);
	}
}
