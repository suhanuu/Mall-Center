package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.admin.mapper.PmsSkuStockMapper;
import com.wsh.hpu.admin.service.PmsSkuStockService;
import com.wsh.hpu.pojo.dto.admin.PmsSkuStockDTO;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.pojo.vo.admin.PmsSkuStockVO;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PmsSkuStockServiceImpl implements PmsSkuStockService {

    @Autowired
    private PmsSkuStockMapper pmsSkuStockMapper;

    /**
     * 根据商品id和关键字段获取SKU库存列表
     * @param pid
     * @param keyword
     * @return
     */
    @Override
    public List<PmsSkuStockVO> getSkuStock(Long pid, String keyword) {
        PmsSkuStock pmsSkuStock = new PmsSkuStock();
        pmsSkuStock.setProductId(pid);
        LambdaQueryWrapper<PmsSkuStock> wrapper = new LambdaQueryWrapper<>();
        //查询条件
        wrapper.like(PmsSkuStock::getSpData, keyword);
        wrapper.eq(PmsSkuStock::getProductId, pid);
        //查询
        List<PmsSkuStock> list = pmsSkuStockMapper.selectList(wrapper);
        if (list == null || list.isEmpty())
        {
            throw new BaseException(MessageConstant.SKU_NOT_FOUND);
        }
        //转换为VO列表
        List<PmsSkuStockVO> pmsSkuStockVOList = new ArrayList<>();
        for (PmsSkuStock skuStock : list) {
            PmsSkuStockVO pmsSkuStockVO = new PmsSkuStockVO();
            BeanUtils.copyProperties(skuStock, pmsSkuStockVO);
            pmsSkuStockVOList.add(pmsSkuStockVO);
        }
        return pmsSkuStockVOList;
    }

    /**
     * 批量更新库存
     * @param pid
     * @param pmsSkuStockDTOList
     */
    @Override
    public void updateSkuStock(Long pid, List<PmsSkuStockDTO> pmsSkuStockDTOList) {
        PmsSkuStock pmsSkuStock = new PmsSkuStock();
        pmsSkuStock.setProductId(pid);
        LambdaQueryWrapper<PmsSkuStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsSkuStock::getProductId, pid);
        //删除该商品下所有旧的SKU
        pmsSkuStockMapper.delete(wrapper);
        if(pmsSkuStockDTOList != null && !pmsSkuStockDTOList.isEmpty()) {
            //插入新的SKU
            for (PmsSkuStockDTO pmsSkuStockDTO : pmsSkuStockDTOList) {
                PmsSkuStock pmsSkuStock1 = new PmsSkuStock();
                BeanUtils.copyProperties(pmsSkuStockDTO, pmsSkuStock1);
                pmsSkuStock1.setProductId(pid);
                pmsSkuStockMapper.insert(pmsSkuStock1);
            }
        }
    }
}
