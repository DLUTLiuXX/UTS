package com.crsc.uts.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crsc.uts.entity.UtsParkpoint;
import com.crsc.uts.service.IUtsParkpointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * @Description: UTS-停靠点
 * @Author: jeecg-boot
 * @Date: 2025-12-21
 * @Version: V1.0
 */
@Tag(name = "UTS-停靠点")
@RestController
@RequestMapping("/utsParkpoint")
@Slf4j
public class UtsParkpointController extends JeecgController<UtsParkpoint, IUtsParkpointService> {
    @Qualifier("utsParkpointServiceImpl")
    @Autowired
    private IUtsParkpointService utsParkpointService;

    /**
     * 分页列表查询
     *
     * @param utsParkpoint
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "UTS-停靠点-分页列表查询")
    @Operation(summary = "UTS-停靠点-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<UtsParkpoint>> queryPageList(UtsParkpoint utsParkpoint,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     @NotNull HttpServletRequest req) {


        QueryWrapper<UtsParkpoint> queryWrapper = QueryGenerator.initQueryWrapper(utsParkpoint, req.getParameterMap());
        Page<UtsParkpoint> page = new Page<UtsParkpoint>(pageNo, pageSize);
        IPage<UtsParkpoint> pageList = utsParkpointService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param utsParkpoint
     * @return
     */
    @AutoLog(value = "UTS-停靠点-添加")
    @Operation(summary = "UTS-停靠点-添加")
    @RequiresPermissions("uts:uts_parkpoint:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody UtsParkpoint utsParkpoint) {
        utsParkpointService.save(utsParkpoint);

        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param utsParkpoint
     * @return
     */
    @AutoLog(value = "UTS-停靠点-编辑")
    @Operation(summary = "UTS-停靠点-编辑")
    @RequiresPermissions("uts:uts_parkpoint:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody UtsParkpoint utsParkpoint) {
        utsParkpointService.updateById(utsParkpoint);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "UTS-停靠点-通过id删除")
    @Operation(summary = "UTS-停靠点-通过id删除")
    @RequiresPermissions("uts:uts_parkpoint:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        utsParkpointService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "UTS-停靠点-批量删除")
    @Operation(summary = "UTS-停靠点-批量删除")
    @RequiresPermissions("uts:uts_parkpoint:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.utsParkpointService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "UTS-停靠点-通过id查询")
    @Operation(summary = "UTS-停靠点-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<UtsParkpoint> queryById(@RequestParam(name = "id", required = true) String id) {
        UtsParkpoint utsParkpoint = utsParkpointService.getById(id);
        if (utsParkpoint == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(utsParkpoint);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param utsParkpoint
     */
    @RequiresPermissions("uts:uts_parkpoint:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsParkpoint utsParkpoint) {
        return super.exportXls(request, utsParkpoint, UtsParkpoint.class, "UTS-停靠点");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("uts:uts_parkpoint:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsParkpoint.class);
    }

}
