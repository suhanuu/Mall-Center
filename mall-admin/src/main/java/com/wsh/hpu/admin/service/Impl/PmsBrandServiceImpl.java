package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.PmsBrandMapper;
import com.wsh.hpu.admin.service.PmsBrandService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.PmsBrandDTO;
import com.wsh.hpu.pojo.entity.PmsBrand;
import com.wsh.hpu.pojo.entity.PmsProduct;
import com.wsh.hpu.pojo.vo.PmsBrandPageVO;
import com.wsh.hpu.pojo.vo.PmsBrandVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PmsBrandServiceImpl implements PmsBrandService {

    @Autowired
    private PmsBrandMapper pmsBrandMapper;
    /**
     * 获取所有品牌
     */
    @Override
    public List<PmsBrandVO> listAll() {

        return pmsBrandMapper.selectList();
    }

    /**
     * 分页查询品牌
     */
    @Override
    public PageResult brandPage(PmsBrandPageVO pmsBrandPageVO) {
        // 1. 创建分页对象
        Page<PmsBrand> page = new Page<>(pmsBrandPageVO.getPageNum(), pmsBrandPageVO.getPageSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<PmsBrand> wrapper = new LambdaQueryWrapper<>();

        String keyword = pmsBrandPageVO.getKeyword();
        // 关键字搜索：品牌名称模糊查询
        if (StringUtils.hasText(keyword)) {
            wrapper.like(PmsBrand::getName, keyword);
        }

        // 按 sort 升序排列
        wrapper.orderByDesc(PmsBrand::getSort);

        // 3. 执行分页查询
        IPage<PmsBrand> result = pmsBrandMapper.selectPage(page, wrapper);

        // 4. 返回分页结果
        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 获取品牌详情
     * @param id
     * @return
     */
    @Override
    public PmsBrandVO getBrandById(Long id) {

        return pmsBrandMapper.getBrandById(id);
    }

    /**
     * 创建品牌
     * @param pmsBrandDTO
     */
    @Override
    public void createBrand(PmsBrandDTO pmsBrandDTO) {
        PmsBrand pmsBrand = new PmsBrand();
        BeanUtils.copyProperties(pmsBrandDTO, pmsBrand);
        // mybatis-plus插入数据库
        pmsBrandMapper.insert(pmsBrand);
    }

    /**
     * 修改品牌
     * @param id
     * @param pmsBrandDTO
     */
    @Override
    public void updateBrand(Long id, PmsBrandDTO pmsBrandDTO) {
        PmsBrand pmsBrand = new PmsBrand();
        BeanUtils.copyProperties(pmsBrandDTO, pmsBrand);
        pmsBrand.setId(id);
        pmsBrandMapper.updateById(pmsBrand); // mybatis-plus更新数据库
    }

    /**
     * 删除品牌
     * @param id
     */
    @Override
    public void deleteBrand(Long id) {
        // mybatis-plus删除数据库
        pmsBrandMapper.deleteById(id);
    }

    /**
     * 批量修改品牌显示状态
     * @param ids
     * @param showStatus
     */
    @Override
    public void updateShowStatus(List<Long> ids, Integer showStatus) {
        pmsBrandMapper.updateShowStatus(ids, showStatus);
    }


}
