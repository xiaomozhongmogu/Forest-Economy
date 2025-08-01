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
    public Result searchUser(UserQueryParam userQueryParam) {
        log.info("User info:{}", userQueryParam);
        PageResult<User> userPageResult = dataManagementService.userPage(userQueryParam);
        return Result.success(userPageResult);
    }

    @DeleteMapping("/farmerInfo/{id}")
    public Result deleteUser(@PathVariable("id") Integer id) {
        log.info("删除农户:{}", id);
        dataManagementService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/farmerInfo")
    public Result editUser(@RequestBody User user) {
        log.info("User info:{}", user);
        dataManagementService.updateUser(user);
        return Result.success();
    }

    @GetMapping("/plotInfo")
    public Result searchCrop(PlotQueryParam plotQueryParam) {
        log.info("Plot info:{}", plotQueryParam);
        PageResult<ProductionPlot> plotPageResult = dataManagementService.plotPage(plotQueryParam);
        return Result.success(plotPageResult);
    }

    @PostMapping("/plotInfo")
    public Result addPlot(@RequestBody ProductionPlot plot) {
        log.info("添加地块:{}", plot);
        dataManagementService.insert(plot);
        return Result.success();
    }

    @DeleteMapping("/plotInfo/{id}")
    public Result deletePlot(@PathVariable("id") Integer id) {
        log.info("删除地块id:{}", id);
        dataManagementService.delete(id);
        return Result.success();
    }

    @PutMapping("/plotInfo")
    public Result editPlot(@RequestBody ProductionPlot productionPlot) {
        log.info("Plot info:{}", productionPlot);
        dataManagementService.updatePlot(productionPlot);
        return Result.success();
    }

    @GetMapping("/cropInfo")
    public Result searchCrop(String cropName, Integer page, Integer pageSize) {
        log.info("Crop info:{}", cropName);
        PageResult<Crop> cropPageResult = dataManagementService.cropPage(cropName, page, pageSize);
        return Result.success(cropPageResult);
    }

    @GetMapping("/cropInfo/{id}")
    public Result searchCropDetails(@PathVariable("id") Integer id) {
        log.info("Crop Detail info:{}", id);
        List<Crop> cropDetailList = dataManagementService.cropDetails(id);
        return Result.success(cropDetailList);
    }
}
