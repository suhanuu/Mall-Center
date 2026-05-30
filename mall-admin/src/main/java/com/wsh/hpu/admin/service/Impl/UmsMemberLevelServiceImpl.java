package com.wsh.hpu.admin.service.Impl;

import com.wsh.hpu.admin.mapper.UmsMemberLevelMapper;
import com.wsh.hpu.admin.service.UmsMemberLevelService;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.UmsMemberLevelDTO;
import com.wsh.hpu.pojo.entity.admin.UmsMemberLevel;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UmsMemberLevelServiceImpl implements UmsMemberLevelService {

    @Autowired
    private UmsMemberLevelMapper umsMemberLevelMapper;

    @Override
    public List<UmsMemberLevel> listAll() {
        return umsMemberLevelMapper.selectList(null);
    }

    @Override
    public UmsMemberLevel getById(Long id) {
        UmsMemberLevel level = umsMemberLevelMapper.selectById(id);
        if (level == null) {
            throw new BaseException(MessageConstant.MEMBER_LEVEL_NOT_FOUND);
        }
        return level;
    }

    @Override
    public void create(UmsMemberLevelDTO dto) {
        UmsMemberLevel level = new UmsMemberLevel();
        BeanUtils.copyProperties(dto, level);
        umsMemberLevelMapper.insert(level);
    }

    @Override
    public void update(Long id, UmsMemberLevelDTO dto) {
        UmsMemberLevel level = new UmsMemberLevel();
        BeanUtils.copyProperties(dto, level);
        level.setId(id);
        umsMemberLevelMapper.updateById(level);
    }

    @Override
    public void delete(Long id) {
        umsMemberLevelMapper.deleteById(id);
    }
}
