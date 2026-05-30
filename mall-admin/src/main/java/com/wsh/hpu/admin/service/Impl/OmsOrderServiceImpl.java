package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.OmsOrderItemMapper;
import com.wsh.hpu.admin.mapper.OmsOrderMapper;
import com.wsh.hpu.admin.service.OmsOrderService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.OmsOrderDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderPageDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderUpdateAdressDTO;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import com.wsh.hpu.pojo.vo.admin.OmsOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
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

    /**
     * 批量发货
     * @param omsOrderDTO
     */
    @Transactional
    @Override
    public void updateDelivery(OmsOrderDTO omsOrderDTO) {
        OmsOrder omsOrder = new OmsOrder();
        omsOrder.setId(omsOrderDTO.getOrderId());
        LambdaQueryWrapper<OmsOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrder::getId, omsOrderDTO.getOrderId());
        //1、判断订单是否存在
        omsOrder = omsOrderMapper.selectOne(queryWrapper);
        if(omsOrder == null)
        {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        //2、判断订单状态
        if(!Objects.equals(omsOrder.getStatus(), OmsOrder.Wait_Delivery)){
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_DELIVER);
        }
        //3、修改订单状态改为已发货
        omsOrder.setStatus(OmsOrder.Already_Delivery);
        //4、添加发货信息
        omsOrder.setDeliveryCompany(omsOrderDTO.getDeliveryCompany());
        omsOrder.setDeliverySn(omsOrderDTO.getDeliverySn());
        omsOrderMapper.update(omsOrder, queryWrapper);

    }

    /**
     * 批量关闭订单
     * @param ids
     */
    @Override
    public void updateClose(List<Long> ids) {
        //List<Long> updateIds = new ArrayList<>();
        for (Long id : ids) {
            OmsOrder omsOrder = new OmsOrder();
            omsOrder.setId(id);
            LambdaQueryWrapper<OmsOrder> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(OmsOrder::getId, id);
            omsOrder = omsOrderMapper.selectOne(queryWrapper);
            //1、判断订单是否存在
            if(omsOrder == null)
            {
                throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
            }
            //2、判断订单状态
            if(!Objects.equals(omsOrder.getStatus(), OmsOrder.Already_Finish)){
                throw new BaseException(MessageConstant.ORDER_STATUS_NOT_COMPLETE);
            }
            //3、修改订单状态改为已关闭
            omsOrder.setStatus(OmsOrder.Already_Close);
            omsOrderMapper.update(omsOrder, queryWrapper);
        }
    }

    /**
     * 批量删除订单
     * @param ids
     */
    //todo 删除订单 是修改订单状态deleteStatus 还是删除数据库
    @Override
    public void delete(List<Long> ids) {
        List<Long> deleteIds = new ArrayList<>();
        for (Long id : ids) {
            OmsOrder omsOrder = new OmsOrder();
            omsOrder.setId(id);
            LambdaQueryWrapper<OmsOrder> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(OmsOrder::getId, id);
            omsOrder = omsOrderMapper.selectOne(queryWrapper);
            //1、判断订单是否存在
            if(omsOrder == null)
            {
                throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
            }
            //2、判断订单状态要在已发货之前
            if(!Objects.equals(omsOrder.getStatus(), OmsOrder.Already_Close)) {
                throw new BaseException(MessageConstant.ORDER_STATUS_NOT_CLOSED);
            }
            deleteIds.add(id);
        }
        omsOrderMapper.deleteBatchIds(deleteIds);
    }

    /**
     * 修改收货人信息
     * @param omsOrderUpdateAdressDTO
     */
    @Override
    public void updateReceiverInfo(OmsOrderUpdateAdressDTO omsOrderUpdateAdressDTO) {
        OmsOrder omsOrder = new OmsOrder();
        omsOrder.setId(omsOrderUpdateAdressDTO.getOrderId());
        //1、判断订单是否存在
        omsOrder = omsOrderMapper.selectById(omsOrderUpdateAdressDTO.getOrderId());
        if(omsOrder == null)
        {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        //2、判断订单是否删除，0-否，1-是
        if(omsOrder.getDeleteStatus() == 1)
        {
            throw new BaseException(MessageConstant.ORDER_DELETED);
        }
        //3、判断订单状态要在已发货之前
        if(omsOrder.getStatus() > OmsOrder.Wait_Delivery){
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_SHIP_OR_PAY);
        }
        omsOrder.setReceiverName(omsOrderUpdateAdressDTO.getReceiverName());//收货人姓名
        omsOrder.setReceiverPhone(omsOrderUpdateAdressDTO.getReceiverPhone());//收货人电话
        omsOrder.setReceiverDetailAddress(omsOrderUpdateAdressDTO.getReceiverDetailAddress());//收货详细地址

        omsOrderMapper.updateById(omsOrder);
    }

    /**
     * 修改订单备注
     * @param orderId
     * @param note
     */
    @Override
    public void updateNote(Long orderId, String note) {

        OmsOrder omsOrder = new OmsOrder();
        omsOrder.setId(orderId);
        //1、判断订单是否存在
        omsOrder = omsOrderMapper.selectById(orderId);
        if(omsOrder == null)
        {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        //2、判断订单是否删除，0-否，1-是
        if(omsOrder.getDeleteStatus() == 1)
        {
            throw new BaseException(MessageConstant.ORDER_DELETED);
        }
        //3、判断订单状态要在已发货之前
        if(omsOrder.getStatus() > OmsOrder.Wait_Delivery){
            throw new BaseException(MessageConstant.ORDER_SHIPPED_NO_NOTE);
        }
        omsOrder.setNote(note);
        omsOrderMapper.updateById(omsOrder);
    }
}
