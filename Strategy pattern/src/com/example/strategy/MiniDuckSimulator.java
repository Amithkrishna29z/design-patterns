package com.example.strategy;

import com.example.strategy.behavior.fly.FlyRocketPowered;
import com.example.strategy.duck.Duck;
import com.example.strategy.duck.MallardDuck;
import com.example.strategy.duck.ModelDuck;

public class MiniDuckSimulator {

    public static void main(String[] args) {
        
        Duck mallard = new MallardDuck();
        mallard.performQuack();
        mallard.performFly();

        Duck model = new ModelDuck();
        model.performFly();

        model.setFlyBehavior(new FlyRocketPowered());
        model.performFly();
    }
    
}
