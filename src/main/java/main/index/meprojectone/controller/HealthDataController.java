package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.vo.HealthDataVo;
import main.index.meprojectone.service.IHealthDataService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 健康数据表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthDataController {

    private final IHealthDataService iHealthDataService;

    @PostMapping("/submit")
    public Result<String> healthData(@RequestBody HealthDataDto healthDataDto) {
        return iHealthDataService.inset(healthDataDto);
    }

    @GetMapping("/getHealthData")
    public Result<List<HealthDataVo>> getHealthData(@RequestParam("userId") Long userId){
        return iHealthDataService.getHealthDatas(userId);
    }
}
