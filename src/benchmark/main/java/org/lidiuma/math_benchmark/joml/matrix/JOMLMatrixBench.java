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

package org.lidiuma.math_benchmark.joml.matrix;

import org.joml2.Float2;
import org.joml2.Float3x3;
import org.joml2.Float3x4;
import org.joml2.FloatQuat;
import org.lidiuma.math_benchmark.base.matrix.BenchDataJOML;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGeneratorFactory;
import static org.lidiuma.math_benchmark.BenchmarkMain.consume;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 2, time = 3, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(1)
@Threads(1)
@OperationsPerInvocation(5)
public class JOMLMatrixBench {

	private BenchDataJOML data;
	private Float3x4 affine;
	private Float3x4 affine2;
	private Float3x3 matrix;
	private Float3x3 matrix2;
	private Float2 pos2;

	@Setup(Level.Iteration)
	public void setupMatrix() {
		data = BenchDataJOML.random();
		final var data1 = BenchDataJOML.random();
		final var data2 = BenchDataJOML.random();
		affine = Float3x4.composeTRS(data1.translation(), data1.quat(), data1.scale());
		affine2 = Float3x4.composeTRS(data2.translation(), data2.quat(), data2.scale());
		matrix = new Float3x3(affine);
		matrix2 = new Float3x3(affine2);
		pos2 = new Float2(data.pos().x(), data.pos().y());
	}

	@Benchmark
	public void affineCreation(Blackhole hole) {
		consume(hole, Float3x4.IDENTITY);
	}

	/// Common case for TRS creation.
	@Benchmark
	public void TRS(Blackhole hole) {
		consume(hole, Float3x4.composeTRS(data.translation(), data.quat(), data.scale()));
	}

	/// Creating the TRS from Affine instead of using the Quaternion.
	@Benchmark
	public void explicitTRS(Blackhole hole) {
		consume(hole, Float3x4.composeTRS(data.translation(), FloatQuat.makeRotationAxis(data.angle(), data.axis()), data.scale()));
	}

	/// Create the TRS from Affine using expensive multiplication.
	@Benchmark
	public void optimisedHeavyTRS(Blackhole hole) {
		consume(hole, new Float3x4()
				.translate(data.translation())
				.rotateAxis(data.angle(), data.axis())
				.scale(data.scale())
		);
	}

	@Benchmark
	public void heavyTRS(Blackhole hole) {
		consume(hole, Float3x4.makeTranslation(data.translation())
				.mul(Float3x4.makeRotationAxis(data.angle(), data.axis())
						.mul(Float3x4.makeScaling(data.scale()))));
	}

	/// I want to check if conversion from Affine3 -> Matrix3 -> Affine3 becomes free or not.
	@Benchmark
	public void mat3MultiplyFromAffine(Blackhole hole) {
		final var mat3 = new Float3x3(affine).mul(new Float3x3(affine2));
		consume(hole, new Float3x4(mat3.getColumn(0), mat3.getColumn(1), mat3.getColumn(2), affine.getTranslation()));
	}

	/// Checks the speed of a Matrix3 * Matrix3.
	@Benchmark
	public void mat3Multiply(Blackhole hole) {
		consume(hole, matrix.mul(matrix2));
	}

	/// Checks the speed of an Affine3 * Affine3.
	@Benchmark
	public void affineMultiply(Blackhole hole) {
		consume(hole, affine.mul(affine2));
	}

	/// Checks the speed of a single vector transform from an Affine3.
	@Benchmark
	public void affineTransform(Blackhole hole) {
		consume(hole, affine.transformPosition(data.pos()));
	}

	/// Checks the speed of a single vector transform from a Matrix3.
	@Benchmark
	public void mat3TransformFloat2(Blackhole hole) {
		consume(hole, matrix.transformPosition(pos2));
	}

	@Benchmark
	public void affineInverse(Blackhole hole) {
		consume(hole, affine.invert());
	}

	@Benchmark
	public void mat3Inverse(Blackhole hole) {
		consume(hole, matrix.invert());
	}

	@Benchmark
	@OperationsPerInvocation(100)
	public Float3x4[] boneAnimation(AnimationContainer container) {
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