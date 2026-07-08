package com.example.strategy.duck;

import com.example.strategy.behavior.fly.FlyNoWay;
import com.example.strategy.behavior.quack.Quack;

public class ModelDuck extends Duck {
    public ModelDuck() {
        flyBehavior = new FlyNoWay();
        quackBehavior = new Quack();
    }

    public void display() {
        System.out.println("I'm a model duck");
    }
}