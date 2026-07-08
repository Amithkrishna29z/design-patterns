package com.example.strategy.duck;

import com.example.strategy.behavior.fly.FlyWithWings;
import com.example.strategy.behavior.quack.Quack;

public class MallardDuck extends Duck {
    public MallardDuck() {
        quackBehavior = new Quack();
        flyBehavior = new FlyWithWings();
    }

    public void display() {
        System.out.println("I'm a real Mallard duck.");
    }
}