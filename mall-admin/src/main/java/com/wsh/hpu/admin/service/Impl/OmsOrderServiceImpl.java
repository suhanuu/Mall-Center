package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.OmsOrderItemMapper;
import com.wsh.hpu.admin.mapper.OmsOrderMapper;
import com.wsh.hpu.admin.service.OmsOrderService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.OmsOrderPageDTO;
import com.wsh.hpu.pojo.entity.OmsOrder;
import com.wsh.hpu.pojo.entity.OmsOrderItem;
import com.wsh.hpu.pojo.vo.OmsOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OmsOrderServiceImpl implements OmsOrderService {

    @Autowired
    private OmsOrderMapper omsOrderMapper;
    @Autowired
    private OmsOrderItemMapper omsOrderItemMapper;

    /**
     * 分页查询订单
     * @param omsOrderPageDTO
     * @return
     */
    @Override
    public PageResult list(OmsOrderPageDTO omsOrderPageDTO) {
        Page<OmsOrder> page = new Page<>(omsOrderPageDTO.getPageNum(), omsOrderPageDTO.getPageSize());
        LambdaQueryWrapper<OmsOrder> queryWrapper = new LambdaQueryWrapper<>();
        // 查询条件
        if(omsOrderPageDTO.getOrderSn() != null)
        {
            queryWrapper.like(OmsOrder::getOrderSn, omsOrderPageDTO.getOrderSn());
        }
        if(omsOrderPageDTO.getStatus() != null)
        {
            queryWrapper.eq(OmsOrder::getStatus, omsOrderPageDTO.getStatus());
        }
        if(omsOrderPageDTO.getCreateTime() != null)
        {
            queryWrapper.eq(OmsOrder::getCreateTime, omsOrderPageDTO.getCreateTime());
        }
        //查询
        IPage<OmsOrder> result = omsOrderMapper.selectPage(page, queryWrapper);

        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 获取订单详情
     * @param id
     * @return
     */
    @Override
    public OmsOrderVO getOrder(Long id) {
        OmsOrder omsOrder = omsOrderMapper.selectById(id);
        //1、判断订单是否存在
        if(omsOrder == null)
        {
            throw new RuntimeException("订单不存在");
        }
        //2、获取订单
        OmsOrderVO omsOrderVO = new OmsOrderVO();
        BeanUtils.copyProperties(omsOrder, omsOrderVO);
        //3、获取订单商品明细
        LambdaQueryWrapper<OmsOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderItem::getOrderId, id);
        List<OmsOrderItem> omsOrderItemList = omsOrderItemMapper.selectList(queryWrapper);
        omsOrderVO.setOmsOrderItemVOList(omsOrderItemList);

        return omsOrderVO;
    }
}
