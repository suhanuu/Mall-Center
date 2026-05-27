package com.wsh.hpu.portal.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.dto.user.UserUpdatePasswordDTO;
import com.wsh.hpu.pojo.entity.user.UmsMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UmsMemberMapper extends BaseMapper<UmsMember> {

}
