package com.example.SmartRestaurant.dto.request;

import com.example.SmartRestaurant.common.enums.HostCommand;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MessageRequest<T> {
    private String id;
    private HostCommand command;
    private T t;
}
