package com.wsh.hpu.portal.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OmsPortalOrderMapper extends BaseMapper<OmsOrder> {


    //获取订单详情

}
