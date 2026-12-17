/*
 * Copyright (c) 2026 Xasmedy
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.lidiuma.math_benchmark.base.matrix;

import org.lidiuma.math.rotation.AxisAngleF32;
import org.lidiuma.math.rotation.QuaternionF32;
import org.lidiuma.math.rotation.Rotations;
import org.lidiuma.math.vector.Vec3F32;
import org.lidiuma.math.vector.Vectors;
import java.util.Random;

public value record BenchData(
        Vec3F32 translation,
        AxisAngleF32 axisAngle,
        QuaternionF32 quat,
        Vec3F32 scale,
        Vec3F32 pos // TODO Point
) {

	private static final Random r = new Random();

	public static BenchData random() {
		final var axis = Vectors.normalize(new Vec3F32(r.nextFloat(), r.nextFloat(), r.nextFloat()));
		return new BenchData(
				new Vec3F32(r.nextFloat(), r.nextFloat(), r.nextFloat()),
				new AxisAngleF32(axis, Rotations.turns(r.nextFloat(0f, 1f))),
				Rotations.normalize(new QuaternionF32(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat())),
				new Vec3F32(r.nextFloat(), r.nextFloat(), r.nextFloat()),
				new Vec3F32(r.nextFloat(), r.nextFloat(), r.nextFloat())
		);
	}
}