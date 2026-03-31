package com.prediction.service;

import com.prediction.dto.PredictionResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.DoubleVector;
import smile.regression.LinearModel;
import smile.regression.RidgeRegression;

@Service
public class PredictionService {

    private LinearModel model;

    @PostConstruct
    public void train() {

        DoubleVector electricity = DoubleVector.of("electricity",
                new double[]{100, 200, 300, 400, 500});

        DoubleVector petrol = DoubleVector.of("petrol",
                new double[]{120, 150, 180, 200, 220});

        DoubleVector wastage = DoubleVector.of("wastage",
                new double[]{10, 20, 50, 60, 90});

        DoubleVector carbon = DoubleVector.of("carbon",
                new double[]{92, 184, 276, 368, 460});

        DataFrame data = DataFrame.of(electricity, petrol, wastage, carbon);

        Formula formula = Formula.lhs("carbon");

         model= RidgeRegression.fit(formula, data, 0.01);
    }

    public PredictionResponse predict(double electricityValue,
                                      double petrolUsedValue,
                                      double wastageValue) {

        double predictedCarbon = predictCarbon1(electricityValue, petrolUsedValue, wastageValue);

        String suggestion = "CO2 level is within safe range.";
        double recommendedElectricity = electricityValue;
        double recommendedPetrol = petrolUsedValue;

        if (predictedCarbon > 500) {

            suggestion = "CO2 level is high. Optimizing electricity and petrol usage.";

            double bestCarbon = predictedCarbon;

            for (double e = electricityValue * 0.7; e <= electricityValue; e += 10) {

                for (double p = petrolUsedValue * 0.5; p <= petrolUsedValue; p += 5) {

                    double carbon = predictCarbon1(e, p, wastageValue);

                    if (carbon < bestCarbon) {
                        bestCarbon = carbon;
                        recommendedElectricity = e;
                        recommendedPetrol = p;
                    }
                }
            }

            predictedCarbon = bestCarbon;
        }

        return new PredictionResponse(
                predictedCarbon,
                suggestion,
                recommendedElectricity,
                recommendedPetrol
        );
    }

    public double predictCarbon1(double electricityValue, double petrolUsedValue, double wastageValue) {

        DoubleVector electricity = DoubleVector.of("electricity", new double[]{electricityValue});
        DoubleVector petrol = DoubleVector.of("petrol", new double[]{petrolUsedValue});
        DoubleVector wastage = DoubleVector.of("wastage", new double[]{wastageValue});

        DataFrame data = DataFrame.of(electricity,petrol,wastage);

        return model.predict(data)[0];
    }

    public double multiply(double electricity, double petrol, double wastage){

        return electricity*petrol*wastage;
    }
}
