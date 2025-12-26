package com.example.validator.Controller;

import com.example.validator.Model.FlinkProcess;
import com.example.validator.Model.ProcessMetrics;
import com.example.validator.Service.ProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/processes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
@Slf4j
public class FlinkProcessController {

    private final ProcessService processService;

    @GetMapping
    public List<FlinkProcess> getAllProcesses() {
        return processService.getAllProcesses();
    }

    @GetMapping("/{id}")
    public FlinkProcess getProcess(@PathVariable Long id) {
        return processService.getProcessById(id);
    }

    @GetMapping("/demo")
    public List<FlinkProcess> getDemoProcesses() {
        log.info("IN getDemoProcesses");
        return processService.getDemoProcesses();
    }

    @PostMapping("/{id}/start")
    public String startProcess(@PathVariable Long id) {
        boolean started = processService.startProcess(id);
        return started ? "Process started successfully" : "Failed to start process";
    }

    @PostMapping("/{id}/stop")
    public String stopProcess(@PathVariable Long id) {
        boolean stopped = processService.stopProcess(id);
        return stopped ? "Process stopped successfully" : "Failed to stop process";
    }

    @GetMapping("/{id}/metrics")
    public ProcessMetrics getProcessMetrics(@PathVariable Long id) {
        return processService.getProcessMetrics(id);
    }

    @PostMapping("/search")
    public List<FlinkProcess> searchProcesses(@RequestBody SearchRequest request) {
        List<FlinkProcess> allProcesses = processService.getAllProcesses();
        return allProcesses.stream()
                .filter(process -> process.getProcessName().toLowerCase()
                        .contains(request.getQuery().toLowerCase()))
                .toList();
    }

    public static class SearchRequest {
        private String query;

        public String getQuery() { return query; }
        public void setQuery(String query) { this.query = query; }
    }
}