/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2024 TechReborn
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

package techreborn.packets;

import reborncore.common.network.NetworkManager;
import techreborn.packets.clientbound.OpenManualPayload;
import techreborn.packets.serverbound.AESUConfigPayload;
import techreborn.packets.serverbound.AutoCraftingLockPayload;
import techreborn.packets.serverbound.ChunkloaderPayload;
import techreborn.packets.serverbound.DetectorRadiusPayload;
import techreborn.packets.serverbound.ExperiencePayload;
import techreborn.packets.serverbound.FusionControlSizePayload;
import techreborn.packets.serverbound.JumpPayload;
import techreborn.packets.serverbound.LaunchSpeedPayload;
import techreborn.packets.serverbound.PumpDepthPayload;
import techreborn.packets.serverbound.PumpRangePayload;
import techreborn.packets.serverbound.QuantumSuitSprintPayload;
import techreborn.packets.serverbound.RefundPayload;
import techreborn.packets.serverbound.RollingMachineLockPayload;
import techreborn.packets.serverbound.StorageUnitLockPayload;
import techreborn.packets.serverbound.SuitNightVisionPayload;

public class Packets {
	public static void register() {
		clientbound();
		serverbound();
	}

	private static void clientbound() {
		NetworkManager.registerClientbound(OpenManualPayload.ID, OpenManualPayload.CODEC);
	}

	private static void serverbound() {
		NetworkManager.registerServerbound(AESUConfigPayload.ID, AESUConfigPayload.CODEC);
		NetworkManager.registerServerbound(AutoCraftingLockPayload.ID, AutoCraftingLockPayload.CODEC);
		NetworkManager.registerServerbound(ChunkloaderPayload.ID, ChunkloaderPayload.CODEC);
		NetworkManager.registerServerbound(DetectorRadiusPayload.ID, DetectorRadiusPayload.CODEC);
		NetworkManager.registerServerbound(ExperiencePayload.ID, ExperiencePayload.CODEC);
		NetworkManager.registerServerbound(FusionControlSizePayload.ID, FusionControlSizePayload.CODEC);
		NetworkManager.registerServerbound(JumpPayload.ID, JumpPayload.CODEC);
		NetworkManager.registerServerbound(LaunchSpeedPayload.ID, LaunchSpeedPayload.CODEC);
		NetworkManager.registerServerbound(PumpDepthPayload.ID, PumpDepthPayload.CODEC);
		NetworkManager.registerServerbound(PumpRangePayload.ID, PumpRangePayload.CODEC);
		NetworkManager.registerServerbound(QuantumSuitSprintPayload.ID, QuantumSuitSprintPayload.CODEC);
		NetworkManager.registerServerbound(RefundPayload.ID, RefundPayload.CODEC);
		NetworkManager.registerServerbound(RollingMachineLockPayload.ID, RollingMachineLockPayload.CODEC);
		NetworkManager.registerServerbound(StorageUnitLockPayload.ID, StorageUnitLockPayload.CODEC);
		NetworkManager.registerServerbound(SuitNightVisionPayload.ID, SuitNightVisionPayload.CODEC);
	}
}
