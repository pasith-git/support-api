package com.bp.api.services;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.bp.api.models.PingResult;

@Service
public class PingService {

    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    public List<PingResult> pingIps(List<PingResult> ips) throws Exception {
        List<Future<PingResult>> futures = ips.stream()
                .map(v -> executor.submit(() -> ping(v)))
                .collect(Collectors.toList());

        List<PingResult> results = new ArrayList<>();
        for (Future<PingResult> future : futures) {
            try {
                results.add(future.get(3, TimeUnit.SECONDS));
            } catch (Exception e) {
                results.add(new PingResult(future.get().getName(), "Unknown", false, -1));
            }
        }
        return results;
    }

    private PingResult ping(PingResult pingResult) {
        try {
            long start = System.currentTimeMillis();
            boolean reachable = InetAddress.getByName(pingResult.getIp()).isReachable(2000);
            long time = System.currentTimeMillis() - start;
            return new PingResult(pingResult.getName(), pingResult.getIp(), reachable, reachable ? time : -1);
        } catch (IOException e) {
            return new PingResult(pingResult.getName(), pingResult.getIp(), false, -1);
        }
    }
}
