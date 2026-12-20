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

package org.lidiuma.math_benchmark.lidiuma_math.matrix;

import org.lidiuma.math.matrix.Affine3F32;
import org.lidiuma.math.matrix.Matrix3F32;
import org.lidiuma.math_benchmark.base.matrix.BenchData;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGeneratorFactory;
import static org.lidiuma.math.matrix.Matrices.inverse;
import static org.lidiuma.math.matrix.Matrices.multiply;
import static org.lidiuma.math.rotation.Rotations.fromAxisAngle;
import static org.lidiuma.math_benchmark.BenchmarkMain.consume;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 2, time = 3, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(1)
@Threads(1)
@OperationsPerInvocation(5)
public class MatrixBench {

	private BenchData data;
	private Affine3F32 affine;
	private Affine3F32 affine2;
	private Matrix3F32 matrix;
	private Matrix3F32 matrix2;

	@Setup(Level.Iteration)
	public void setupMatrix() {
		data = BenchData.random();
		final var data1 = BenchData.random();
		final var data2 = BenchData.random();
		affine = Affine3F32.of(data1.translation(), data1.quat(), data1.scale());
		affine2 = Affine3F32.of(data2.translation(), data2.quat(), data2.scale());
		matrix = affine.matrix3();
		matrix2 = affine2.matrix3();
	}

	@Benchmark
	public void affineCreation(Blackhole hole) {
		consume(hole, Affine3F32.IDENTITY);
	}

	/// Common case for TRS creation.
	@Benchmark
	public void TRS(Blackhole hole) {
		consume(hole, Affine3F32.of(data.translation(), data.quat(), data.scale()));
	}

	/// Creating the TRS from Affine instead of using the Quaternion.
	@Benchmark
	public void explicitTRS(Blackhole hole) {
		consume(hole, Affine3F32.of(data.translation(), fromAxisAngle(data.axisAngle().axis(), data.axisAngle().angle()), data.scale()));
	}

	/// Create the TRS from Affine using expensive multiplication.
	@Benchmark
	public void heavyTRS(Blackhole hole) {
		final var translation = Affine3F32.fromTranslation(data.translation());
		final var rotation = Affine3F32.fromRotation(fromAxisAngle(data.axisAngle().axis(), data.axisAngle().angle()));
		final var scale = Affine3F32.fromScale(data.scale());
		consume(hole, multiply(translation, multiply(rotation, scale)));
	}

	/// I want to check if conversion from Affine3 -> Matrix3 -> Affine3 becomes free or not.
	@Benchmark
	public void mat3MultiplyFromAffine(Blackhole hole) {
		consume(hole, new Affine3F32(multiply(affine.matrix3(), affine2.matrix3()), affine.translation()));
	}

	/// Checks the speed of a Matrix3 * Matrix3.
	@Benchmark
	public void mat3Multiply(Blackhole hole) {
		consume(hole, multiply(matrix, matrix2));
	}

	/// Checks the speed of an Affine3 * Affine3.
	@Benchmark
	public void affineMultiply(Blackhole hole) {
		consume(hole, multiply(affine, affine2));
	}

	/// Checks the speed of a single vector transform from an Affine3.
	@Benchmark
	public void affineTransform(Blackhole hole) {
		consume(hole, multiply(affine, data.pos()));
	}

	/// Checks the speed of a single vector transform from a Matrix3.
	@Benchmark
	public void mat3Transform(Blackhole hole) {
		consume(hole, multiply(matrix, data.pos()));
	}

	@Benchmark
	public void affineInverse(Blackhole hole) {
		consume(hole, inverse(affine));
	}

	@Benchmark
	public void mat3Inverse(Blackhole hole) {
		consume(hole, inverse(matrix));
	}

	@Benchmark
	@OperationsPerInvocation(100)
	public Affine3F32[] boneAnimation(AnimationContainer container) {
		return container.animation.process();
	}
	
	@State(Scope.Benchmark)
	public static class AnimationContainer {
		private BoneAnimation animation;
		
		@Param("100")
		public int operationMultiplier;
		
		@Setup(Level.Iteration)
		public void setupContainer() {
			animation = new BoneAnimation(operationMultiplier, RandomGeneratorFactory.getDefault().create(32231212134522L));
		}
	}
}