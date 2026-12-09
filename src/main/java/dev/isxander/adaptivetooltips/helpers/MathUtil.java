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

public final class MathUtil {
	private MathUtil() {
	}

	/// Clamps an int like the old `Mth.clamp(int, int, int)`: unlike [Math#clamp(long, int, int)],
	/// this does not throw when `min > max` (the minimum wins).
	public static int clamp(int value, int min, int max) {
		return value < min ? min : Math.min(value, max);
	}
}
