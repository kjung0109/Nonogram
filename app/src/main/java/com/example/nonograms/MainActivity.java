package com.example.nonograms;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final int GRID_SIZE = 5; // 5x5 버튼 그리드
    private int life = 3; //기본 생명력
    private TextView textView; //생명력 표시
    private Cell[][] buttons = new Cell[GRID_SIZE][GRID_SIZE];
    private TextView[][] rowHints = new TextView[GRID_SIZE][3]; // 행 힌트 TextView
    private TextView[][] colHints = new TextView[3][GRID_SIZE]; // 열 힌트 TextView
    private ToggleButton toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //UI 초기화
        TableLayout tableLayout = findViewById(R.id.tableLayout);
        toggleButton = findViewById(R.id.toggleButton);
        textView = findViewById(R.id.textView);
        updateLife(); //초기 생명력 표시

        ViewGroup.LayoutParams textViewlayoutParams = new TableRow.LayoutParams(40, 40);

        //그리드 생성
        for (int i = 0; i < GRID_SIZE + 3; i++) {
            TableRow tableRow = new TableRow(this);
            tableLayout.addView(tableRow);

            for (int j = 0; j < GRID_SIZE + 3; j++) {
                if (i < 3 && j < 3) {
                    // 상단 왼쪽 빈 셀
                    TextView emptyCell = new TextView(this);
                    emptyCell.setText("");
                    tableRow.addView(emptyCell);
                } else if (i < 3) {
                    // 열 힌트
                    TextView colHint = new TextView(this);
                    colHint.setGravity(Gravity.CENTER);
                    colHint.setLayoutParams(textViewlayoutParams);
                    colHints[i][j - 3] = colHint;
                    tableRow.addView(colHint);
                } else if (j < 3) {
                    // 행 힌트
                    TextView rowHint = new TextView(this);
                    rowHint.setGravity(Gravity.CENTER);
                    rowHint.setLayoutParams(textViewlayoutParams);
                    rowHints[i - 3][j] = rowHint;
                    tableRow.addView(rowHint);
                } else {
                    // Cell 버튼
                    Cell button = new Cell(this);
                    buttons[i - 3][j - 3] = button;
                    tableRow.addView(button);

                    // 클릭 이벤트
                    button.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (toggleButton.isChecked()) {
                                //토글 버튼=on : X표시
                                ((Cell) v).toggleX();
                            } else {
                                //토글 버튼=off : 검정 사각형 찾기
                                if (!((Cell) v).markBlackSquare()) {
                                    life--; //틀리면 생명력 1씩 감소
                                    updateLife();
                                    gameover();
                                }else
                                    gameover(); // 검정 사각형 모두 찾으면 게임 종료
                            }
                        }
                    });
                }
            }
        }
        calculateHints(); //힌트 계산
    }

    private void calculateHints() {
        // 행 힌트 계산
        for (int i = 0; i < GRID_SIZE; i++) {
            ArrayList<Integer> hints = new ArrayList<>();
            int count = 0;

            for (int j = 0; j < GRID_SIZE; j++) {
                if (buttons[i][j].isBlackSquare()) {
                    count++;
                } else if (count > 0) {
                    hints.add(count);
                    count = 0;
                }
            }
            if (count > 0) hints.add(count);

            updateHintText(rowHints[i], hints);
        }

        // 열 힌트 계산
        for (int j = 0; j < GRID_SIZE; j++) {
            ArrayList<Integer> hints = new ArrayList<>();
            int count = 0;

            for (int i = 0; i < GRID_SIZE; i++) {
                if (buttons[i][j].isBlackSquare()) {
                    count++;
                } else if (count > 0) {
                    hints.add(count);
                    count = 0;
                }
            }
            if (count > 0) hints.add(count);

            updateHintText(colHints, j, hints);
        }
    }
    /*
    * 힌트 업데이트 메소드
    * @param hintViews 힌트 TextView 배열
    * @param hints 힌트 값 리스트
    * */
    private void updateHintText(TextView[] hintViews, ArrayList<Integer> hints) {
        // 힌트 없으면 0으로 초기화
        if (hints.isEmpty()) {
            hintViews[2].setText("0");
            hintViews[1].setText("");
            hintViews[0].setText("");
            return;
        }

        int hintIndex = 2; // 오른쪽 끝 TextView부터 시작
        for (int k = hints.size() - 1; k >= 0; k--) {
            if (hintIndex >= 0) {
                hintViews[hintIndex].setText(String.valueOf(hints.get(k)));
            }
            hintIndex--;
        }

        // 남은 TextView는 초기화
        while (hintIndex >= 0) {
            hintViews[hintIndex].setText("");
            hintIndex--;
        }
    }

    private void updateHintText(TextView[][] hintViews, int colIndex, ArrayList<Integer> hints) {
        if (hints.isEmpty()) {
            hintViews[2][colIndex].setText("0");
            hintViews[1][colIndex].setText("");
            hintViews[0][colIndex].setText("");
            return;
        }

        int hintIndex = 2; // 아래쪽부터 채움
        for (int k = hints.size() - 1; k >= 0; k--) {
            if (hintIndex >= 0) {
                hintViews[hintIndex][colIndex].setText(String.valueOf(hints.get(k)));
            }
            hintIndex--;
        }

        // 남은 TextView 초기화
        while (hintIndex >= 0) {
            hintViews[hintIndex][colIndex].setText("");
            hintIndex--;
        }
    }

    private void updateLife(){
        textView.setText("Life : " + life);
    }

    private void gameover(){
        if(life == 0){
            //생명력 0 되면 게임 종료
            new AlertDialog.Builder(this)
                    .setTitle("Game Over")
                    .setPositiveButton("OK", (dialog, which) -> disableAllCells())
                    .setCancelable(false)
                    .show();
        } else if (Cell.getNumBlackSquares() == 0) {
            //모든 검정 사각형 다 찾으면 Win
            new AlertDialog.Builder(this)
                    .setTitle("Win")
                    .setPositiveButton("OK", (dialog, which) -> disableAllCells())
                    .setCancelable(false)
                    .show();
        }
    }

    //게임 종료 시 모든 Cell 비활성화
    private void disableAllCells() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                buttons[i][j].setEnabled(false); // 모든 Cell 비활성화
            }
        }
    }
}