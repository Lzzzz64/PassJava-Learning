package org.example.passjava.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.passjava.member.entity.UmsUser;
import org.example.passjava.member.mapper.UmsUserMapper;
import org.example.passjava.member.service.InternalUserService;
import org.example.passjava.member.vo.UmsUserSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class InternalUserServiceImpl implements InternalUserService {
    @Autowired
    private UmsUserMapper umsUserMapper;

    @Override
    public UmsUserSummaryVO getUser(Long userId) {
        UmsUser umsUser = umsUserMapper.selectOne(
                new LambdaQueryWrapper<UmsUser>()
                        .eq(UmsUser::getRole, "USER")
                        .eq(UmsUser::getId, userId)
        );

        if(umsUser == null)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "用户名不存在或被禁用");

        UmsUserSummaryVO umsUserSummaryVO = new UmsUserSummaryVO();
        umsUserSummaryVO.setUserId(umsUser.getId());
        umsUserSummaryVO.setUsername(umsUser.getUsername());
        umsUserSummaryVO.setNickname(umsUser.getNickname());
        return umsUserSummaryVO;
    }

    @Override
    public List<UmsUserSummaryVO> getAllUsers() {
        List<UmsUser> umsUsers = umsUserMapper.selectList(
                new LambdaQueryWrapper<UmsUser>()
                        .eq(UmsUser::getRole, "USER")
        );
        List<UmsUserSummaryVO> umsUserSummaryVOList = new ArrayList<>();
        for(UmsUser umsUser : umsUsers) {
            UmsUserSummaryVO umsUserSummaryVO = new UmsUserSummaryVO();
            umsUserSummaryVO.setUserId(umsUser.getId());
            umsUserSummaryVO.setUsername(umsUser.getUsername());
            umsUserSummaryVO.setNickname(umsUser.getNickname());
            umsUserSummaryVOList.add(umsUserSummaryVO);
        }
        return umsUserSummaryVOList;
    }
}
