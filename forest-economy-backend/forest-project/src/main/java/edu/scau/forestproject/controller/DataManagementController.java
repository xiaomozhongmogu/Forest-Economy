package edu.scau.forestproject.controller;

import edu.scau.forestproject.pojo.*;
import edu.scau.forestproject.pojo.crop.Crop;
import edu.scau.forestproject.pojo.plot.PlotQueryParam;
import edu.scau.forestproject.pojo.plot.ProductionPlot;
import edu.scau.forestproject.pojo.user.User;
import edu.scau.forestproject.pojo.user.UserQueryParam;
import edu.scau.forestproject.service.DataManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
//@RequestMapping("/data_management")
public class DataManagementController {

    @Autowired
    private DataManagementService dataManagementService;

    @GetMapping("/farmerInfo")//农户信息
    public Result getUserPage(UserQueryParam userQueryParam) {
        log.info("User info:{}", userQueryParam);
        PageResult<User> userPageResult = dataManagementService.getUserPage(userQueryParam);
        return Result.success(userPageResult);
    }

    @DeleteMapping("/farmerInfo/{id}")
    public Result deleteUser(@PathVariable("id") Integer id) {
        log.info("删除农户:{}", id);
        dataManagementService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/farmerInfo")
    public Result updateUser(@RequestBody User user) {
        log.info("User info:{}", user);
        dataManagementService.updateUser(user);
        return Result.success();
    }

    @GetMapping("/plotInfo")
    public Result getPlotPage(PlotQueryParam plotQueryParam) {
        log.info("Plot info:{}", plotQueryParam);
        PageResult<ProductionPlot> plotPageResult = dataManagementService.getPlotPage(plotQueryParam);
        return Result.success(plotPageResult);
    }

    @PostMapping("/plotInfo")
    public Result createPlot(@RequestBody ProductionPlot plot) {
        log.info("添加地块:{}", plot);
        dataManagementService.createPlot(plot);
        return Result.success();
    }

    @DeleteMapping("/plotInfo/{id}")
    public Result deletePlot(@PathVariable("id") Integer id) {
        log.info("删除地块id:{}", id);
        dataManagementService.deletePlot(id);
        return Result.success();
    }

    @PutMapping("/plotInfo")
    public Result updatePlot(@RequestBody ProductionPlot productionPlot) {
        log.info("Plot info:{}", productionPlot);
        dataManagementService.updatePlot(productionPlot);
        return Result.success();
    }

    @GetMapping("/cropInfo")
    public Result getCropPage(String cropName, Integer page, Integer pageSize) {
        log.info("Crop info:{}", cropName);
        PageResult<Crop> cropPageResult = dataManagementService.getCropPage(cropName, page, pageSize);
        return Result.success(cropPageResult);
    }

    @GetMapping("/cropInfo/{id}")
    public Result getCropDetails(@PathVariable("id") Integer id) {
        log.info("Crop Detail info:{}", id);
        List<Crop> cropDetailList = dataManagementService.getCropDetails(id);
        return Result.success(cropDetailList);
    }
}
