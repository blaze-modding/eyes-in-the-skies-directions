package com.blazecake.greg_test;

import net.minecraft.item.ItemStack;

import com.blazecake.greg_test.launch.LaunchContent;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;

public class SatelliteRecipes {

    public static void register() {
        // Dish controller (HV assembler, 30 s at 480 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_HV.get(1),
                ItemList.Circuit_Advanced.get(4),
                ItemList.Sensor_HV.get(2),
                ItemList.Emitter_HV.get(1),
                new ItemStack(MyMod.TitanitePlate, 8))
            .itemOutputs(new ItemStack(MyMod.gregTestBlock))
            .duration(600)
            .eut(480)
            .addTo(RecipeMaps.assemblerRecipes);

// Feedhorn (HV assembler, 20 s at 480 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Circuit_Advanced.get(2),
                ItemList.Sensor_HV.get(2),
                new ItemStack(MyMod.TitanitePlate, 4))
            .itemOutputs(new ItemStack(MyMod.satelliteBlock))
            .duration(400)
            .eut(480)
            .addTo(RecipeMaps.assemblerRecipes);

// Dish reflector panel x2 (LV assembler, 5 s at 30 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(MyMod.TitanitePlate, 1))
            .itemOutputs(new ItemStack(MyMod.satelliteDishPanel, 2))
            .duration(100)
            .eut(30)
            .addTo(RecipeMaps.assemblerRecipes);
        System.out.println("[greg_test] registering recipes: frame="
            + GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TungstenSteel, 1)
            + " hull=" + ItemList.Hull_HV.get(1)
            + " circuit=" + ItemList.Circuit_Data.get(4)
            + " titanite=" + MyMod.TitanitePlate);
        // Satellite casing x4 (MV assembler, 10 s at 120 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.TungstenSteel, 1),
                new ItemStack(MyMod.TitanitePlate, 4))
            .itemOutputs(new ItemStack(MyMod.sattelitecasingBlock, 4))
            .duration(200)
            .eut(120)
            .addTo(RecipeMaps.assemblerRecipes);

        // Launch platform block x4 (LV assembler, 5 s at 30 EU/t)
        // Launch platform block x4 (HV mixer, 20 s at 480 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                GTOreDictUnificator.get(OrePrefixes.dust, Materials.Concrete, 4),
                GTOreDictUnificator.get(OrePrefixes.dust, Materials.Obsidian, 2),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Iron, 1))
            .fluidInputs(Materials.Water.getFluid(1000))
            .itemOutputs(new ItemStack(MyMod.launchPadBlock, 4))
            .duration(400)
            .eut(480)
            .addTo(RecipeMaps.mixerRecipes);

        // Launch pad (HV assembler, 30 s at 480 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_HV.get(1),
                ItemList.Circuit_Advanced.get(4),
                ItemList.Electric_Motor_HV.get(4),
                ItemList.Robot_Arm_HV.get(2),
                new ItemStack(MyMod.TitanitePlate, 8))
            .itemOutputs(new ItemStack(LaunchContent.launchPad))
            .duration(600)
            .eut(480)
            .addTo(RecipeMaps.assemblerRecipes);

        // Surveillance satellite (EV assembler, 60 s at 1920 EU/t)
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Circuit_Data.get(4),
                ItemList.Sensor_EV.get(2),
                ItemList.Emitter_EV.get(1),
                ItemList.Field_Generator_HV.get(1),
                new ItemStack(MyMod.TitanitePlate, 8))
            .itemOutputs(new ItemStack(LaunchContent.satellite))
            .duration(1200)
            .eut(1920)
            .addTo(RecipeMaps.assemblerRecipes);
    }
}
