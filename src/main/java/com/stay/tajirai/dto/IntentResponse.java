package com.stay.tajirai.dto;

import com.stay.tajirai.enums.CustomerIntent;

public record IntentResponse(CustomerIntent customerIntent,String productName) {
}
