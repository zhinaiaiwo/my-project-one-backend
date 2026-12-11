package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.dto.HealthDataDto;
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

    private final IHealthDataService iHealthDataService;

    /** 插入身体信息（监护人可为同家庭被监护人代录）。 */
    @PostMapping("/submit")
    public Result<String> healthData(@RequestBody HealthDataDto healthDataDto) {
        return iHealthDataService.inset(healthDataDto, UserContext.getUserId());
    }

    /** 修改已录入的身体信息。 */
    @PutMapping("/update")
    public Result<String> updateHealthData(@RequestBody HealthDataDto healthDataDto) {
        return iHealthDataService.updateInformation(healthDataDto, UserContext.getUserId());
    }

    /** 获取对应人的身体信息。 */
    @GetMapping("/getHealthData")
    public Result<List<HealthDataVo>> getHealthData(@RequestParam("userId") Long userId) {
        return iHealthDataService.getHealthDatas(userId);
    }

    /** 获取折线图信息（最近 7 条）。 */
    @GetMapping("/getHealthDataMonth")
    public Result<List<HealthDataTabelVo>> getHealthDataMonth(@RequestParam("userId") Long userId) {
        return iHealthDataService.getHealthDataMonthList(userId);
    }

    /** 删除（逻辑删除）一条健康记录。 */
    @DeleteMapping("/deleteHealthInformation")
    public Result<String> deleteInformation(@RequestParam("informationId") Long informationId) {
        return iHealthDataService.deleteInformationById(informationId, UserContext.getUserId());
    }
}
