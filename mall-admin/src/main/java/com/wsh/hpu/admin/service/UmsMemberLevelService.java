package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.dto.admin.UmsMemberLevelDTO;
import com.wsh.hpu.pojo.entity.admin.UmsMemberLevel;

import java.util.List;

public interface UmsMemberLevelService {

    /**
     * 获取所有会员等级
     */
    List<UmsMemberLevel> listAll();

    /**
     * 根据ID获取等级详情
     */
    UmsMemberLevel getById(Long id);

    /**
     * 创建会员等级
     */
    void create(UmsMemberLevelDTO dto);

    /**
     * 修改会员等级
     */
    void update(Long id, UmsMemberLevelDTO dto);

    /**
     * 删除会员等级
     */
    void delete(Long id);
}
