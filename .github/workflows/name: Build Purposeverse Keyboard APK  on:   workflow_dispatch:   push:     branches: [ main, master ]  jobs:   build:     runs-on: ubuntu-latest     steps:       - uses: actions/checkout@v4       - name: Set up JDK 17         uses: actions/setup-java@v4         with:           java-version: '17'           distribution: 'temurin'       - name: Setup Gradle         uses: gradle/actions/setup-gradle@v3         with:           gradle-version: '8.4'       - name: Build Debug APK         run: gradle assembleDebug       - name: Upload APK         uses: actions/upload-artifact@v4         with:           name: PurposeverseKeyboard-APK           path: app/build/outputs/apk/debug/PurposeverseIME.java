package com.purposeverse.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;

public class PurposeverseIME extends InputMethodService {

    private LinearLayout layerLetters;
    private LinearLayout layerNumbers;
    private Button btnToggleNum;
    private boolean showingNumbers = false;

    @Override
    public View onCreateInputView() {
        View root = getLayoutInflater().inflate(R.layout.keyboard_view, null);

        layerLetters = root.findViewById(R.id.layer_letters);
        layerNumbers = root.findViewById(R.id.layer_numbers);
        btnToggleNum = root.findViewById(R.id.btn_toggle_num);

        attachCharacterListeners(layerLetters);
        attachCharacterListeners(layerNumbers);

        btnToggleNum.setOnClickListener(v -> {
            showingNumbers = !showingNumbers;
            layerLetters.setVisibility(showingNumbers ? View.GONE : View.VISIBLE);
            layerNumbers.setVisibility(showingNumbers ? View.VISIBLE : View.GONE);
            btnToggleNum.setText(showingNumbers ? "ABC" : "123");
        });

        root.findViewById(R.id.btn_switch_ime).setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });

        root.findViewById(R.id.btn_space).setOnClickListener(v -> commit(" "));

        root.findViewById(R.id.btn_enter).setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        });

        View.OnClickListener delListener = v -> handleBackspace();
        root.findViewById(R.id.btn_del_letters).setOnClickListener(delListener);
        root.findViewById(R.id.btn_del_numbers).setOnClickListener(delListener);

        return root;
    }

    private void attachCharacterListeners(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                attachCharacterListeners((ViewGroup) child);
            } else if (child instanceof Button) {
                int id = child.getId();
                if (id != R.id.btn_del_letters && id != R.id.btn_del_numbers) {
                    Button btn = (Button) child;
                    btn.setOnClickListener(v -> commit(btn.getText().toString()));
                }
            }
        }
    }

    private void commit(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
    }

    private void handleBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence before = ic.getTextBeforeCursor(3, 0);
        if (before != null && before.length() > 0) {
            String s = before.toString();
            if (s.endsWith("••") || s.endsWith("\u0332") || s.endsWith("\u0333") || s.endsWith("\u0336")) {
                ic.deleteSurroundingText(2, 0);
            } else {
                ic.deleteSurroundingText(1, 0);
            }
        }
    }
}
