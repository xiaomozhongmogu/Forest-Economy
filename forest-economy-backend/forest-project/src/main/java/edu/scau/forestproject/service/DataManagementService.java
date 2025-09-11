package edu.scau.forestproject.service;

import edu.scau.forestproject.pojo.*;
import edu.scau.forestproject.pojo.crop.Crop;
import edu.scau.forestproject.pojo.plot.PlotQueryParam;
import edu.scau.forestproject.pojo.plot.ProductionPlot;
import edu.scau.forestproject.pojo.user.User;
import edu.scau.forestproject.pojo.user.UserQueryParam;

import java.util.List;

public interface DataManagementService {

    PageResult<User> getUserPage(UserQueryParam userQueryParam);

    void deleteUser(Integer id);//删除用户

    PageResult<ProductionPlot> getPlotPage(PlotQueryParam plotQueryParam);

    void createPlot(ProductionPlot plot);

    void updateUser(User user);

    void updatePlot(ProductionPlot productionPlot);

    void deletePlot(Integer id);//删除地块

    PageResult<Crop> getCropPage(String cropName, Integer page, Integer pageSize);

    List<Crop> getCropDetails(Integer id);
}
