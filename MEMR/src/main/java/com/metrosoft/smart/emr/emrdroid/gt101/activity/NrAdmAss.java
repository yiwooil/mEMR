package com.metrosoft.smart.emr.emrdroid.gt101.activity;

import android.app.ProgressDialog;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import com.metrosoft.smart.emr.emrdroid.gt101.R;
import com.metrosoft.smart.emr.emrdroid.gt101.helper.ResultSetHelper;
import com.metrosoft.smart.emr.emrdroid.gt101.utils.EmrSettingsUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class NrAdmAss extends MyActivity {
    // TV95의 복합 항목은 VB의 Chr(22)로 구분한다.
    private static final String TV95_SEPARATOR = "\u0016";

    private enum ColumnFormat { TEXT, PACKED, CHOICE }

    private static final class Tv95Column {
        final String name;
        final ColumnFormat format;
        final int[] controls;

        Tv95Column(String name, ColumnFormat format, int... controls) {
            this.name = name;
            this.format = format;
            this.controls = controls;
        }
    }

    private static final Tv95Column[] TV95_COLUMNS = {
        new Tv95Column("dx", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_dx),
        new Tv95Column("tel", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_tel),
        new Tv95Column("ad_path", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_ad_path_0,
                R.id.nr_adm_ass_chk_ad_path_1,
                R.id.nr_adm_ass_chk_ad_path_2),
        new Tv95Column("ad_method", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_ad_method_0,
                R.id.nr_adm_ass_chk_ad_method_1,
                R.id.nr_adm_ass_chk_ad_method_2,
                R.id.nr_adm_ass_chk_ad_method_3),
        new Tv95Column("ad_ad_tpr", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_ad_ad_tpr_0,
                R.id.nr_adm_ass_txt_ad_ad_tpr_1,
                R.id.nr_adm_ass_txt_ad_ad_tpr_2,
                R.id.nr_adm_ass_txt_ad_ad_tpr_3,
                R.id.nr_adm_ass_txt_ad_ad_tpr_4),
        new Tv95Column("height", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_height),
        new Tv95Column("job", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_job),
        new Tv95Column("religion", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_religion),
        new Tv95Column("edu_l", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_edu_l),
        new Tv95Column("ad_obj", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ad_obj),
        new Tv95Column("ill_st", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ill_st),
        new Tv95Column("mj_dx", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_mj_dx),
        new Tv95Column("so_desc", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_so_desc),
        new Tv95Column("old_ill", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_old_ill_0,
                R.id.nr_adm_ass_chk_old_ill_1,
                R.id.nr_adm_ass_chk_old_ill_2,
                R.id.nr_adm_ass_chk_old_ill_3,
                R.id.nr_adm_ass_chk_old_ill_4,
                R.id.nr_adm_ass_txt_old_ill_0,
                R.id.nr_adm_ass_txt_old_ill_1,
                R.id.nr_adm_ass_txt_old_ill_2,
                R.id.nr_adm_ass_txt_old_ill_3,
                R.id.nr_adm_ass_txt_old_ill_4,
                R.id.nr_adm_ass_chk_old_ill_5),
        new Tv95Column("fhx", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_fhx_0,
                R.id.nr_adm_ass_chk_fhx_1,
                R.id.nr_adm_ass_chk_fhx_2,
                R.id.nr_adm_ass_chk_fhx_3,
                R.id.nr_adm_ass_chk_fhx_4,
                R.id.nr_adm_ass_txt_fhx_0,
                R.id.nr_adm_ass_txt_fhx_1,
                R.id.nr_adm_ass_txt_fhx_2,
                R.id.nr_adm_ass_txt_fhx_3,
                R.id.nr_adm_ass_txt_fhx_4,
                R.id.nr_adm_ass_chk_fhx_5),
        new Tv95Column("med_st", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_med_st_0,
                R.id.nr_adm_ass_chk_med_st_1,
                R.id.nr_adm_ass_txt_med_st_0,
                R.id.nr_adm_ass_txt_med_st_sub_0,
                R.id.nr_adm_ass_txt_med_st_sub_1),
        new Tv95Column("c_food", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_c_food_0,
                R.id.nr_adm_ass_chk_c_food_1),
        new Tv95Column("c_anti", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_c_anti_0,
                R.id.nr_adm_ass_chk_c_anti_1,
                R.id.nr_adm_ass_chk_c_anti_2,
                R.id.nr_adm_ass_chk_c_anti_3,
                R.id.nr_adm_ass_chk_c_anti_4),
        new Tv95Column("anti", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_anti),
        new Tv95Column("pregnancy", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_pregnancy_0,
                R.id.nr_adm_ass_chk_pregnancy_1),
        new Tv95Column("ad_op_his", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ad_op_his),
        new Tv95Column("respirator", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_respirator_0,
                R.id.nr_adm_ass_chk_respirator_1,
                R.id.nr_adm_ass_chk_respirator_sub_0,
                R.id.nr_adm_ass_chk_respirator_sub_1,
                R.id.nr_adm_ass_chk_respirator_sub_2,
                R.id.nr_adm_ass_chk_respirator_sub_3),
        new Tv95Column("dong", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_dong_0,
                R.id.nr_adm_ass_chk_dong_1,
                R.id.nr_adm_ass_chk_dong_sub_0,
                R.id.nr_adm_ass_chk_dong_sub_1,
                R.id.nr_adm_ass_chk_dong_sub_2,
                R.id.nr_adm_ass_chk_dong_sub_3,
                R.id.nr_adm_ass_chk_dong_sub_4),
        new Tv95Column("paralysis", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_paralysis_0,
                R.id.nr_adm_ass_chk_paralysis_1,
                R.id.nr_adm_ass_chk_paralysis_sub_0,
                R.id.nr_adm_ass_chk_paralysis_sub_1,
                R.id.nr_adm_ass_chk_paralysis_sub_2,
                R.id.nr_adm_ass_chk_paralysis_sub_3),
        new Tv95Column("deformaition", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_deformaition_0,
                R.id.nr_adm_ass_chk_deformaition_1,
                R.id.nr_adm_ass_txt_deformaition),
        new Tv95Column("sight", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_sight_0,
                R.id.nr_adm_ass_chk_sight_1,
                R.id.nr_adm_ass_chk_sight_sub_0,
                R.id.nr_adm_ass_chk_sight_sub_1,
                R.id.nr_adm_ass_chk_sight_sub_2),
        new Tv95Column("hearing", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_hearing_0,
                R.id.nr_adm_ass_chk_hearing_1,
                R.id.nr_adm_ass_chk_hearing_2),
        new Tv95Column("skin_st", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_skin_st_0,
                R.id.nr_adm_ass_chk_skin_st_1,
                R.id.nr_adm_ass_chk_skin_st_sub_0,
                R.id.nr_adm_ass_chk_skin_st_sub_1,
                R.id.nr_adm_ass_chk_skin_st_sub_2,
                R.id.nr_adm_ass_chk_skin_st_sub_3,
                R.id.nr_adm_ass_chk_skin_st_sub_4,
                R.id.nr_adm_ass_chk_skin_st_sub_5,
                R.id.nr_adm_ass_chk_skin_st_sub_6,
                R.id.nr_adm_ass_chk_skin_st_sub_7,
                R.id.nr_adm_ass_chk_skin_st_sub_8,
                R.id.nr_adm_ass_chk_skin_st_sub_9,
                R.id.nr_adm_ass_chk_skin_st_sub_10),
        new Tv95Column("skin_color", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_skin_color_0,
                R.id.nr_adm_ass_chk_skin_color_1,
                R.id.nr_adm_ass_chk_skin_color_2,
                R.id.nr_adm_ass_chk_skin_color_3,
                R.id.nr_adm_ass_chk_skin_color_4),
        new Tv95Column("css", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_0,
                R.id.nr_adm_ass_chk_css_1,
                R.id.nr_adm_ass_chk_css_sub_0,
                R.id.nr_adm_ass_chk_css_sub_1,
                R.id.nr_adm_ass_chk_css_sub_2),
        new Tv95Column("css_st", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_st_0,
                R.id.nr_adm_ass_chk_css_st_1,
                R.id.nr_adm_ass_chk_css_st_2,
                R.id.nr_adm_ass_chk_css_st_3),
        new Tv95Column("css_comm", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_comm_0,
                R.id.nr_adm_ass_chk_css_comm_1,
                R.id.nr_adm_ass_chk_css_comm_2,
                R.id.nr_adm_ass_chk_css_comm_3),
        new Tv95Column("css_emotion", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_emotion_0,
                R.id.nr_adm_ass_chk_css_emotion_1,
                R.id.nr_adm_ass_chk_css_emotion_2,
                R.id.nr_adm_ass_chk_css_emotion_3,
                R.id.nr_adm_ass_chk_css_emotion_4,
                R.id.nr_adm_ass_chk_css_emotion_5),
        new Tv95Column("stool", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_stool_0,
                R.id.nr_adm_ass_txt_stool_1,
                R.id.nr_adm_ass_txt_stool_2,
                R.id.nr_adm_ass_txt_stool_3,
                R.id.nr_adm_ass_txt_stool_4,
                R.id.nr_adm_ass_txt_stool_5,
                R.id.nr_adm_ass_txt_stool_6),
        new Tv95Column("urin", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_urin_0,
                R.id.nr_adm_ass_txt_urin_1,
                R.id.nr_adm_ass_txt_urin_2,
                R.id.nr_adm_ass_txt_urin_3,
                R.id.nr_adm_ass_chk_urin_0,
                R.id.nr_adm_ass_chk_urin_1,
                R.id.nr_adm_ass_chk_urin_2,
                R.id.nr_adm_ass_chk_urin_3,
                R.id.nr_adm_ass_chk_urin_4),
        new Tv95Column("sleep", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_sleep_0,
                R.id.nr_adm_ass_txt_sleep_1,
                R.id.nr_adm_ass_txt_sleep_2),
        new Tv95Column("algol", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_algol_0,
                R.id.nr_adm_ass_txt_algol_1),
        new Tv95Column("smoking", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_smoking),
        new Tv95Column("evacuate", ColumnFormat.CHOICE,
                R.id.nr_adm_ass_chk_evacuate_0,
                R.id.nr_adm_ass_chk_evacuate_1,
                R.id.nr_adm_ass_chk_evacuate_2),
        new Tv95Column("bloodban", ColumnFormat.CHOICE,
                R.id.nr_adm_ass_chk_bloodban_0,
                R.id.nr_adm_ass_chk_bloodban_1),
        new Tv95Column("svc_nm", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_svc_nm),
        new Tv95Column("empid", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_empid)
    };

    private String mPid;
    private String mBededt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState, R.layout.nr_adm_ass, "닫기");
        mPid = getIntent().getStringExtra("pid");
        mBededt = getIntent().getStringExtra("bededt");
        setQueryButton(true);
        setButton2(true, "저장", BUTTON_TYPE_SAVE);
        allowAtMostOneChecked(findViewById(R.id.nr_adm_ass_ad_path_group));
        allowAtMostOneChecked(findViewById(R.id.nr_adm_ass_ad_method_group));

        if (Build.VERSION.SDK_INT >= 35) {
            View scroll = findViewById(R.id.nr_adm_ass_scroll);
            scroll.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(insets.left, 0, insets.right, insets.bottom);
                return windowInsets;
            });
        }

        if (savedInstanceState == null) {
            findViewById(R.id.nr_adm_ass_form).requestFocus();
        }
    }

    @Override
    public void onClickQueryButton(View view) {
        if (!canSendRequest()) {
            return;
        }

        HashMap<String, String> params = requestParams("18");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            entry.setValue(Uri.encode(entry.getValue()));
        }
        mDialog = ProgressDialog.show(this, "", getString(R.string.query_wait_message), true);
        new Thread(() -> {
            String response = getXml("ChartServlet", params);
            boolean failed = getXmlError();
            String errorMessage = getXmlErrorMessage();
            mHandler.post(() -> afterQuery(response, failed, errorMessage));
        }).start();
    }

    @Override
    public void onClickButton2(View view) {
        if (!canSendRequest()) {
            return;
        }

        // Named POST parameters contain the screen's TV95 values. The server keeps
        // any columns or trailing packed values that this screen does not edit.
        HashMap<String, String> params = requestParams("19");
        try {
            for (Tv95Column column : TV95_COLUMNS) {
                params.put(column.name, readFormColumn(column));
            }
        } catch (IllegalArgumentException e) {
            showSimpleDialog(e.getMessage());
            return;
        }

        String authorId = params.get("empid").trim();
        if (authorId.isEmpty()) {
            authorId = params.get("userid").trim();
        }
        if (authorId.isEmpty()) {
            showSimpleDialog("작성자 ID를 확인해주세요.");
            return;
        }
        params.put("empid", authorId);

        mDialog = ProgressDialog.show(this, "", getString(R.string.process_wait_message), true);
        new Thread(() -> {
            String response = getXmlPost("ChartServlet", params);
            boolean failed = getXmlError();
            String errorMessage = getXmlErrorMessage();
            mHandler.post(() -> afterSave(response, failed, errorMessage));
        }).start();
    }

    private boolean canSendRequest() {
        if (mDialog != null) {
            return false;
        }
        if (TextUtils.isEmpty(mPid) || TextUtils.isEmpty(mBededt)) {
            showSimpleDialog("환자 ID와 입원일을 확인해주세요.");
            return false;
        }
        return true;
    }

    private HashMap<String, String> requestParams(String mode) {
        HashMap<String, String> params = new HashMap<>();
        params.put("hospitalid", getHospitalId());
        params.put("userid", getUserId());
        params.put("pid", mPid);
        params.put("bededt", mBededt);
        params.put("mode", mode);
        return params;
    }

    @Override
    protected void onDestroy() {
        dismissRequestDialog();
        super.onDestroy();
    }

    private void afterQuery(String response, boolean failed, String errorMessage) {
        if (isFinishing() || mDialog == null) {
            return;
        }
        dismissRequestDialog();

        if (failed) {
            showSimpleDialog(TextUtils.isEmpty(errorMessage) ? "조회 중 오류가 발생했습니다." : errorMessage);
            return;
        }

        try {
            ResultSetHelper records = new ResultSetHelper(response,
                    EmrSettingsUtil.getMaskYn(getBaseContext()));
            if (records.getReturnCode() < 0) {
                showSimpleDialog(records.getReturnDesc());
                return;
            }
            if (records.getRecordCount() == 0) {
                displayAssessment(null);
                showSimpleDialog(R.string.no_data_message);
                return;
            }

            String pid = records.getString(0, "pid").trim();
            String bededt = records.getString(0, "bededt").trim().replace("-", "");
            if (!mPid.trim().equals(pid) || !mBededt.trim().replace("-", "").equals(bededt)) {
                showSimpleDialog("조회 결과의 환자 ID 또는 입원일이 선택한 환자와 일치하지 않습니다.");
                return;
            }

            displayAssessment(records);
            showToastText("조회되었습니다.", true);
        } catch (JSONException e) {
            showSimpleDialog("간호정보조사지 조회 응답 형식이 올바르지 않습니다.");
        }
    }

    private void afterSave(String response, boolean failed, String errorMessage) {
        if (isFinishing() || mDialog == null) {
            return;
        }
        dismissRequestDialog();

        String saveError = "간호정보조사지 저장 결과를 확인할 수 없습니다.";
        if (failed) {
            showSimpleDialog(TextUtils.isEmpty(errorMessage) ? saveError : errorMessage);
            return;
        }

        String result = response == null ? "" : response.trim();
        if ("Y".equals(result)) {
            showSimpleDialog(R.string.save_success);
            return;
        }
        if (result.startsWith("[")) {
            try {
                JSONObject status = new JSONArray(result).getJSONArray(0).getJSONObject(0);
                if (status.getInt("return_code") > 0) {
                    showSimpleDialog(R.string.save_success);
                    return;
                }
                String description = status.optString("return_desc");
                if (!TextUtils.isEmpty(description) && !"ok".equalsIgnoreCase(description)) {
                    saveError = description;
                }
            } catch (JSONException ignored) {
                // An unrecognized response does not confirm the save.
            }
        } else if (!result.isEmpty() && !result.startsWith("<")) {
            saveError = result;
        }
        showSimpleDialog(saveError);
    }

    private void dismissRequestDialog() {
        if (mDialog != null) {
            mDialog.dismiss();
            mDialog = null;
        }
    }

    private void displayAssessment(ResultSetHelper records) throws JSONException {
        // mode=18은 기존 서블릿의 결과 형식으로 TV95 컬럼과 TA13.EMPNM을 반환한다.
        // 받은 값을 모두 해석한 뒤 화면에 반영한다.
        Map<Integer, String> values = new LinkedHashMap<>();
        for (Tv95Column column : TV95_COLUMNS) {
            String stored = getColumn(records, column.name);
            switch (column.format) {
                case TEXT:
                    values.put(column.controls[0], stored);
                    break;
                case PACKED:
                    String[] parts = stored.split(TV95_SEPARATOR, -1);
                    for (int i = 0; i < column.controls.length; i++) {
                        values.put(column.controls[i], i < parts.length ? parts[i] : "");
                    }
                    break;
                case CHOICE:
                    String selected = stored.trim();
                    for (int i = 0; i < column.controls.length; i++) {
                        values.put(column.controls[i], Integer.toString(i).equals(selected) ? "1" : "");
                    }
                    break;
            }
        }
        values.put(R.id.nr_adm_ass_txt_empnm, getColumn(records, "empnm"));

        for (Map.Entry<Integer, String> entry : values.entrySet()) {
            View control = findViewById(entry.getKey());
            String value = entry.getValue();
            if (control instanceof CheckBox) {
                ((CheckBox) control).setChecked("1".equals(value.trim()));
            } else {
                ((TextView) control).setText(value);
            }
        }
    }

    private static String getColumn(ResultSetHelper records, String column) throws JSONException {
        return records == null ? "" : records.getString(0, column);
    }

    private String readFormColumn(Tv95Column column) {
        switch (column.format) {
            case TEXT:
                return ((TextView) findViewById(column.controls[0])).getText().toString();
            case CHOICE:
                return readFormChoice(column);
            case PACKED:
                StringBuilder value = new StringBuilder();
                for (int i = 0; i < column.controls.length; i++) {
                    if (i > 0) {
                        value.append(TV95_SEPARATOR);
                    }
                    View control = findViewById(column.controls[i]);
                    if (control instanceof CheckBox) {
                        value.append(((CheckBox) control).isChecked() ? '1' : '0');
                    } else {
                        String part = ((TextView) control).getText().toString();
                        if (part.contains(TV95_SEPARATOR)) {
                            throw new IllegalArgumentException("입력값에 사용할 수 없는 구분 문자가 있습니다.");
                        }
                        value.append(part);
                    }
                }
                return value.toString();
            default:
                throw new IllegalStateException("Unknown TV95 column format");
        }
    }

    private String readFormChoice(Tv95Column column) {
        String choice = "";
        for (int i = 0; i < column.controls.length; i++) {
            if (((CheckBox) findViewById(column.controls[i])).isChecked()) {
                if (!choice.isEmpty()) {
                    throw new IllegalArgumentException(
                            "대피유형과 채혈금지는 각각 하나만 선택해주세요.");
                }
                choice = Integer.toString(i);
            }
        }
        return choice;
    }

    private void allowAtMostOneChecked(ViewGroup group) {
        CompoundButton.OnCheckedChangeListener listener = (selected, checked) -> {
            if (!checked) {
                return;
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                CheckBox option = (CheckBox) group.getChildAt(i);
                if (option != selected) {
                    option.setChecked(false);
                }
            }
        };
        for (int i = 0; i < group.getChildCount(); i++) {
            ((CheckBox) group.getChildAt(i)).setOnCheckedChangeListener(listener);
        }
    }
}
