package com.example.nonograms;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.TableRow;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Random;

public class Cell extends AppCompatButton{
    private boolean blackSquare; // 검정 사각형인지 아닌지
    private boolean checked;     // X 표시 or not
    private static int numBlackSquares = 0; // 남은 검정 사각형 수

    public Cell(@NonNull Context context){
        super(context);
        this.setBackgroundResource(R.drawable.cell_selector);
        initialize();
    }

    private void initialize() {
        // 검정 사각형 초기화
        blackSquare = new Random().nextBoolean(); // 50% 확률로 검정 사각형 설정
        checked = false;

        if (blackSquare) {
            numBlackSquares++;
        }

        // layoutParams 설정 및 모양 설정
        setGravity(Gravity.CENTER);
        setLayoutParams(new TableRow.LayoutParams(120, 120));
        setText(""); // 초기 텍스트는 비어 있음
    }

    public boolean isBlackSquare(){
        return blackSquare;
    }

    public static int getNumBlackSquares(){
        return numBlackSquares;
    }

    public boolean markBlackSquare(){
        if(checked) // 이미 X표시가 되어있으면 동작X
            return true;

        if(blackSquare){
            //검정 사각형인 경우
            setBackgroundResource(R.drawable.cell_pressed_shape);
            setEnabled(false); // 더 이상 클릭 불가
            numBlackSquares--;
            return true;
        } else {
            // 검정 사각형이 아닌 경우
            toggleX();
            return false;
        }
    }

    // X 표시 토글
    public boolean toggleX() {
        if (!checked) {
            setText("X");
        } else {
            setText("");
        }
        checked = !checked;
        return checked;
    }
}
