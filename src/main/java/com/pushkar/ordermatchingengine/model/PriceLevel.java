package com.pushkar.ordermatchingengine.model;

import java.math.BigDecimal;

public record PriceLevel(BigDecimal price, BigDecimal quantity) {}