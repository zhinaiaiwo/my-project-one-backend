package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.vo.HealthDataTabelVo;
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
//    todo 删除和更改还没写

    private final IHealthDataService iHealthDataService;

    /**
     * 插入身体信息
     * @param healthDataDto
     * @return
     */
    @PostMapping("/submit")
    public Result<String> healthData(@RequestBody HealthDataDto healthDataDto) {
        return iHealthDataService.inset(healthDataDto);
    }

    /**
     * 获取对应人的身体信息
     * @param userId
     * @return
     */
    @GetMapping("/getHealthData")
    public Result<List<HealthDataVo>> getHealthData(@RequestParam("userId") Long userId){
        return iHealthDataService.getHealthDatas(userId);
    }

    /**
     * 获取则线图的信息
     * @param userId
     * @return
     */
    @GetMapping("/getHealthDataMonth")
    public Result<List<HealthDataTabelVo>> getHealthDataMonth(@RequestParam("userId") Long userId){
        return iHealthDataService.getHealthDataMonthList(userId);
    }

    @DeleteMapping("/deleteHealthInformation")
    public Result<String> deleteInformation(@RequestParam("informationId") Long informationId) {
        return iHealthDataService.deleteInformationById(informationId);
    }
}
