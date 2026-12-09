/*
 * Copyright (C) 2026 isXander
 *
 * This file is part of Adaptive Tooltips.
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package dev.isxander.adaptivetooltips.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.adaptivetooltips.config.AdaptiveTooltipConfig;
import dev.isxander.adaptivetooltips.helpers.ItemTooltipMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Tooltip.class)
public class TooltipMixin implements ItemTooltipMarker {
	@Unique private boolean isItemTooltip;

	@ModifyReturnValue(
			method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;",
			at = @At("RETURN")
	)
	private static Tooltip markItemTooltip(Tooltip tooltip) {
		((ItemTooltipMarker) tooltip).adaptiveTooltips$setItemTooltip(true);
		return tooltip;
	}

	/// Since 26.4, item tooltips go through [Tooltip] and vanilla wraps them at a fixed width.
	/// Adaptive Tooltips wraps item tooltips itself at render time, so only split on explicit line breaks here.
	@WrapOperation(
			method = "toCharSequence",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/components/Tooltip;splitTooltip(Lnet/minecraft/client/Minecraft;Lnet/minecraft/network/chat/Component;)Ljava/util/List;"
			)
	)
	private List<FormattedCharSequence> preventItemWrapping(
			Minecraft minecraft,
			Component message,
			Operation<List<FormattedCharSequence>> operation
	) {
		if (this.isItemTooltip)
			return minecraft.font.split(message, Integer.MAX_VALUE);
		return operation.call(minecraft, message);
	}

	@WrapOperation(
			method = "splitTooltip",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/Font;split(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;"
			)
	)
	private static List<FormattedCharSequence> preventWrapping(
			Font instance,
			FormattedText input,
			int maxWidth,
			Operation<List<FormattedCharSequence>> operation
	) {
		// still split on explicit line breaks, as vanilla joins multi-line tooltips with newlines
		if (AdaptiveTooltipConfig.HANDLER.instance().overwriteVanillaWrapping)
			return operation.call(instance, input, Integer.MAX_VALUE);
		return operation.call(instance, input, maxWidth);
	}

	@Override
	public boolean adaptiveTooltips$isItemTooltip() {
		return this.isItemTooltip;
	}

	@Override
	public void adaptiveTooltips$setItemTooltip(boolean itemTooltip) {
		this.isItemTooltip = itemTooltip;
	}
}
