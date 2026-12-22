package org.example.passjava.member.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.passjava.member.common.Result;
import org.example.passjava.member.entity.UmsUser;
import org.example.passjava.member.service.InternalUserService;
import org.example.passjava.member.service.UmsUserService;
import org.example.passjava.member.vo.UmsUserSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth/internal")
@Tag(name = "内部用户管理")
public class InternalUserController {
    @Autowired
    private InternalUserService internalUserService;

    /**
     * 根据userId获取USER用户信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @Tag(name = "根据id获取用户信息")
    public Result<UmsUserSummaryVO> getUser(@PathVariable Long id) {
        UmsUserSummaryVO umsUserSummaryVO = internalUserService.getUser(id);
        return Result.success(umsUserSummaryVO, "获取用户信息成功");
    }


    /**
     * 查询所有role为USER的用户信息
     * @return
     */
    @GetMapping
    public Result<List<UmsUserSummaryVO>> getUsers() {
        List<UmsUserSummaryVO> allUsers = internalUserService.getAllUsers();
        return Result.success(allUsers, "获取所有用户信息成功");
    }
}
