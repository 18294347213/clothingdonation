package com.example.springbootmybatisplus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springbootmybatisplus.common.Result;
import com.example.springbootmybatisplus.entity.Partner;
import com.example.springbootmybatisplus.service.impl.PartnerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/partner")
public class PartnerController {
    private final PartnerService partnerService;

    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }

    // 获取所有合作伙伴（分页）
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        Page<Partner> partnerPage = partnerService.page(
                new Page<>(page, size),
                new LambdaQueryWrapper<Partner>().orderByDesc(Partner::getPartnerId)
        );
        return Result.success(partnerPage);
    }

    // 添加合作伙伴
    @PostMapping("/add")
    public Result add(@RequestBody Partner partner) {
        if (partnerService.save(partner)) {
            return Result.success("添加成功");
        }
        return Result.fail("添加失败");
    }

    // 修改合作伙伴
    @PutMapping("/update")
    public Result update(@RequestBody Partner partner) {
        if (partnerService.updateById(partner)) {
            return Result.success("修改成功");
        }
        return Result.fail("修改失败");
    }

    // 删除合作伙伴
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        if (partnerService.removeById(id)) {
            return Result.success("删除成功");
        }
        return Result.fail("删除失败");
    }
}