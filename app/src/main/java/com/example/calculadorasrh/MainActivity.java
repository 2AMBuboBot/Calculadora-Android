package com.example.calculadorasrh;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText resultDisplay;
    private double currentNumber = 0;
    private String currentOperator = "";
    private boolean isNewCalculation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultDisplay = findViewById(R.id.result_display);

        setupNumberButtons();
        setupOperatorButtons();
        setupClearAndEqualsButtons();
    }

    private void setupNumberButtons() {
        int[] numberButtonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_decimal
        };

        View.OnClickListener numberClickListener = v -> {
            Button b = (Button) v;
            String buttonText = b.getText().toString();
            String currentText = resultDisplay.getText().toString();

            if (isNewCalculation) {
                if (buttonText.equals(".")) {
                    resultDisplay.setText("0.");
                } else {
                    resultDisplay.setText(buttonText);
                }
                isNewCalculation = false;
            } else {
                if (buttonText.equals(".") && currentText.contains(".")) {
                    return;
                }
                if (currentText.equals("0") && !buttonText.equals(".")) {
                    resultDisplay.setText(buttonText);
                } else {
                    resultDisplay.append(buttonText);
                }
            }
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }
    }

    private void setupOperatorButtons() {
        int[] operatorButtonIds = {
                R.id.btn_add, R.id.btn_subtract, R.id.btn_multiply, R.id.btn_divide
        };

        View.OnClickListener operatorClickListener = v -> {
            Button b = (Button) v;
            String operator = b.getText().toString();

            try {
                currentNumber = Double.parseDouble(resultDisplay.getText().toString());
                currentOperator = operator;
                isNewCalculation = true;
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Error de formato", Toast.LENGTH_SHORT).show();
                clear();
            }
        };

        for (int id : operatorButtonIds) {
            findViewById(id).setOnClickListener(operatorClickListener);
        }
    }

    private void setupClearAndEqualsButtons() {
        findViewById(R.id.btn_clear).setOnClickListener(v -> clear());

        findViewById(R.id.btn_equals).setOnClickListener(v -> calculateResult());

        findViewById(R.id.btn_backspace).setOnClickListener(v -> {
            String currentText = resultDisplay.getText().toString();
            if (currentText.length() > 1 && !isNewCalculation) {
                resultDisplay.setText(currentText.substring(0, currentText.length() - 1));
            } else {
                resultDisplay.setText("0");
                isNewCalculation = true;
            }
        });
    }

    private void clear() {
        resultDisplay.setText("0");
        currentNumber = 0;
        currentOperator = "";
        isNewCalculation = true;
    }

    private void calculateResult() {
        if (currentOperator.isEmpty() || isNewCalculation) {
            return;
        }

        double secondNumber;
        try {
            secondNumber = Double.parseDouble(resultDisplay.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Número inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        double result = 0;
        boolean error = false;

        switch (currentOperator) {
            case "+":
                result = currentNumber + secondNumber;
                break;
            case "-":
                result = currentNumber - secondNumber;
                break;
            case "*":
                result = currentNumber * secondNumber;
                break;
            case "/":
                if (secondNumber == 0) {
                    Toast.makeText(this, "¡Error! División por cero", Toast.LENGTH_LONG).show();
                    error = true;
                    clear();
                } else {
                    result = currentNumber / secondNumber;
                }
                break;
        }

        if (!error) {
            if (result == (long) result) {
                resultDisplay.setText(String.format("%d", (long) result));
            } else {
                resultDisplay.setText(String.format("%s", result));
            }

            currentNumber = result;
            currentOperator = "";
            isNewCalculation = true;
        }
    }
}