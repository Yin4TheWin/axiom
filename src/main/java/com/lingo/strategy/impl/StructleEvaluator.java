package com.lingo.strategy.impl;

import org.springframework.stereotype.Component;


@Component
public class StructleEvaluator extends HigherLowerGenericEvaluator {

    @Override
    public int getGameType() {
        return 2; 
    }

}