package test;

import org.openjdk.jmh.annotations.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import java.util.concurrent.TimeUnit;


@BenchmarkMode(Mode.AverageTime) // Measures how long it takes to do this once
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
@Fork(1)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // 5 warm-up loops
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // 5 real loops 
public class LatencyMemoryBenchmark {

    // A tiny data block that takes up almost no space
    public static class SmallData {
        int value;
        public SmallData(int value) {
            this.value = value;
        }
    }

    private List<SmallData> list;

    @Param({"2000"}) // Small size (safety)
    public int listSize;

    @Setup(Level.Iteration)
    public void setUp() {
        // Creates a small list before the test starts
        list = new ArrayList<>(listSize);
        for (int i = 0; i < listSize; i++) {
            list.add(new SmallData(i));
        }
    }

    @Benchmark
    public List<SmallData> testMemoryAllocation() {
        // 1. Memory Processing: Mixes up the list order
        Collections.shuffle(list);

        // 2. Memory Allocation: Creates a small new list in RAM
        List<SmallData> newList = new ArrayList<>();
        for (SmallData data : list) {
            if (data.value % 2 == 0) {
                newList.add(new SmallData(data.value)); // Allocates a piece of memory
            }
        }
        
        // Returns the list so the compiler doesn't ignore our test
        return newList;
    }

    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(LatencyMemoryBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}