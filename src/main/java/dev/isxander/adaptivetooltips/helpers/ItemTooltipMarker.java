/*
 * Copyright (C) 2026 isXander
 *
 * This file is part of Adaptive Tooltips.
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package dev.isxander.adaptivetooltips.helpers;

/// Implemented on [net.minecraft.client.gui.components.Tooltip] by mixin to mark tooltips
/// created for item stacks.
public interface ItemTooltipMarker {
	boolean adaptiveTooltips$isItemTooltip();

	void adaptiveTooltips$setItemTooltip(boolean itemTooltip);
}
