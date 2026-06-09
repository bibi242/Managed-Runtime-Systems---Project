package test;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import java.util.concurrent.TimeUnit;


@BenchmarkMode(Mode.Throughput) // Measures "Ops per second"
@OutputTimeUnit(TimeUnit.SECONDS) // Results in operations per second
@State(Scope.Thread)
public class PrimeBenchmark {

    // This is the number we will check for primality
    private int numberToCheck = 10007; 

    @Benchmark
    @Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // Warmup phase to allow the JVM to optimize the code before measurement
    @Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // Measurement phase
    @Fork(1) // Run the benchmark in a separate process
    public void testPrimeCalculation(Blackhole bh) {
        // We use a simple loop to check if a number is prime
        boolean isPrime = true;
        for (int i = 2; i <= Math.sqrt(numberToCheck); i++) {
            if (numberToCheck % i == 0) {
                isPrime = false;
                break;
            }
        }
        // The Blackhole consumes the result so the compiler doesn't delete the loop
        bh.consume(isPrime);
    }
    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder() // Configure the benchmark options
                .include(PrimeBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run(); // Run the benchmark
    }
}   