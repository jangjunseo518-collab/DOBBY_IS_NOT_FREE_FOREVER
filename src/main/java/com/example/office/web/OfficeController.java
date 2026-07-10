package com.example.office.web;

import com.example.office.manager.ManagerService;
import com.example.office.manager.ManagerService.ManagerResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 가상 오피스의 입구. 평소 하던 @RestController 그대로다.
 *
 *  POST /assign        → 업무를 관리자에게 넘김
 *  GET  /departments   → 현재 등록된 부서 목록 확인
 */
@RestController
public class OfficeController {

    private final ManagerService manager;

    public OfficeController(ManagerService manager) {
        this.manager = manager;
    }

    @PostMapping("/assign")
    public List<ManagerResult> assign(@RequestBody TaskRequest request) {   // List 로 변경
        return manager.assign(request.task(), request.pipeline(), request.projectName());
    }

    @GetMapping("/departments")
    public List<String> departments() {
        return manager.departmentNames();
    }

    /** 요청 바디: { "task": "..." } */
    public record TaskRequest(String task, List<String> pipeline, String projectName) {
    }
}
