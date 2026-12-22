package org.example.passjava.member.service;

import org.example.passjava.member.vo.UmsUserSummaryVO;

import java.util.List;

public interface InternalUserService {
    UmsUserSummaryVO getUser(Long userId);
    List<UmsUserSummaryVO> getAllUsers();
}
