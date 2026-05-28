package com.wsh.hpu.pojo.vo.user;

import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import com.wsh.hpu.pojo.entity.user.UserOrderDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetUserOrderDetainVO {
    private OmsOrder omsOrder;
    private List<OmsOrderItem> orderItemList;
}
