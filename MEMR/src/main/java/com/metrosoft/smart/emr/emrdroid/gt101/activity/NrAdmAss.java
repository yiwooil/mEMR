package com.metrosoft.smart.emr.emrdroid.gt101.activity;

import android.app.ProgressDialog;
import android.content.Intent;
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

    private static final String TV95_SEPARATOR = "\u0016"; // CHAR(22)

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
        // 진단명
        new Tv95Column("dx", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_dx),
        // 전화번호
        new Tv95Column("tel", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_tel),
        // 입원경로 (외래, 응급실, 기타 순서)
        new Tv95Column("ad_path", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_ad_path_0,
                R.id.nr_adm_ass_chk_ad_path_1,
                R.id.nr_adm_ass_chk_ad_path_2),
        // 입원방법 (도보, 앉는차, 눕는차, 기타 순서)
        new Tv95Column("ad_method", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_ad_method_0,
                R.id.nr_adm_ass_chk_ad_method_1,
                R.id.nr_adm_ass_chk_ad_method_2,
                R.id.nr_adm_ass_chk_ad_method_3),
        // 활력증상 (혈압, 체온, 맥박, 호흡, 체중 순서)
        new Tv95Column("ad_ad_tpr", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_ad_ad_tpr_0,
                R.id.nr_adm_ass_txt_ad_ad_tpr_1,
                R.id.nr_adm_ass_txt_ad_ad_tpr_2,
                R.id.nr_adm_ass_txt_ad_ad_tpr_3,
                R.id.nr_adm_ass_txt_ad_ad_tpr_4),
        // 신장 (cm)
        new Tv95Column("height", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_height),
        // 직업
        new Tv95Column("job", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_job),
        // 종교
        new Tv95Column("religion", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_religion),
        // 문화/종교적 특수성
        new Tv95Column("edu_l", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_edu_l),
        // 입원동기
        new Tv95Column("ad_obj", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ad_obj),
        // 발병일
        new Tv95Column("ill_st", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ill_st),
        // 주증상
        new Tv95Column("mj_dx", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_mj_dx),
        // 주증상 상세
        new Tv95Column("so_desc", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_so_desc),
        // 과거병력. 당뇨, 고혈압, 간염, 결핵, 기타 체크값을 먼저 담는다.
        // 같은 순서의 상세값 뒤에 없음 체크값을 담는다.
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
        // 가족병력. 당뇨, 고혈압, 간염, 결핵, 암 체크값을 먼저 담는다.
        // 같은 순서의 상세값 뒤에 해당 없음 체크값을 담는다.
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
        // 약물 알레르기 없음, 있음, 최근투약상태, 약물 상세, 음식 상세 순서
        new Tv95Column("med_st", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_med_st_0,
                R.id.nr_adm_ass_chk_med_st_1,
                R.id.nr_adm_ass_txt_med_st_0,
                R.id.nr_adm_ass_txt_med_st_sub_0,
                R.id.nr_adm_ass_txt_med_st_sub_1),
        // 음식 알레르기 체크값 (없음, 있음 순서)
        new Tv95Column("c_food", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_c_food_0,
                R.id.nr_adm_ass_chk_c_food_1),
        // 항생제 알레르기 체크값 (없음, 있음, 페니실린계, 기타베타락탐계, 기타 순서)
        new Tv95Column("c_anti", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_c_anti_0,
                R.id.nr_adm_ass_chk_c_anti_1,
                R.id.nr_adm_ass_chk_c_anti_2,
                R.id.nr_adm_ass_chk_c_anti_3,
                R.id.nr_adm_ass_chk_c_anti_4),
        // 기타 항생제 알레르기 상세
        new Tv95Column("anti", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_anti),
        // 임신 여부 (없음, 있음 순서)
        new Tv95Column("pregnancy", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_pregnancy_0,
                R.id.nr_adm_ass_chk_pregnancy_1),
        // 입원 및 수술경력
        new Tv95Column("ad_op_his", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_ad_op_his),
        // 호흡기 문제 (없음, 있음, 호흡곤란, 청색증, 기침, 가래 순서)
        new Tv95Column("respirator", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_respirator_0,
                R.id.nr_adm_ass_chk_respirator_1,
                R.id.nr_adm_ass_chk_respirator_sub_0,
                R.id.nr_adm_ass_chk_respirator_sub_1,
                R.id.nr_adm_ass_chk_respirator_sub_2,
                R.id.nr_adm_ass_chk_respirator_sub_3),
        // 동통 (없음, 있음-부위정도, 둔함, 쑤심, 퍼짐, 예리함, 찌르는 듯함 순서)
        new Tv95Column("dong", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_dong_0,
                R.id.nr_adm_ass_chk_dong_1,
                R.id.nr_adm_ass_chk_dong_sub_0,
                R.id.nr_adm_ass_chk_dong_sub_1,
                R.id.nr_adm_ass_chk_dong_sub_2,
                R.id.nr_adm_ass_chk_dong_sub_3,
                R.id.nr_adm_ass_chk_dong_sub_4),
        // 마비 및 쇠약 (없음, 있음, 상지 좌, 상지 우, 하지 좌, 하지 우 순서)
        new Tv95Column("paralysis", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_paralysis_0,
                R.id.nr_adm_ass_chk_paralysis_1,
                R.id.nr_adm_ass_chk_paralysis_sub_0,
                R.id.nr_adm_ass_chk_paralysis_sub_1,
                R.id.nr_adm_ass_chk_paralysis_sub_2,
                R.id.nr_adm_ass_chk_paralysis_sub_3),
        // 명백한 기형 (없음, 있음, 보조기구 입력값 순서)
        new Tv95Column("deformaition", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_deformaition_0,
                R.id.nr_adm_ass_chk_deformaition_1,
                R.id.nr_adm_ass_txt_deformaition),
        // 시력장애 (없음, 있음, 의안, 안경, 콘텍트렌즈 순서)
        new Tv95Column("sight", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_sight_0,
                R.id.nr_adm_ass_chk_sight_1,
                R.id.nr_adm_ass_chk_sight_sub_0,
                R.id.nr_adm_ass_chk_sight_sub_1,
                R.id.nr_adm_ass_chk_sight_sub_2),
        // 청력장애 (없음, 있음, 보청기 순서)
        new Tv95Column("hearing", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_hearing_0,
                R.id.nr_adm_ass_chk_hearing_1,
                R.id.nr_adm_ass_chk_hearing_2),
        // 피부상태 (정상, 비정상, 발진, 물집, 흉터, 상처, 반점, 욕창,
        // 발한, 건조, 불결함, 소양감, 부종 순서)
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
        // 피부색깔 (정상, 창백, 홍조, 청색조, 황달 순서)
        new Tv95Column("skin_color", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_skin_color_0,
                R.id.nr_adm_ass_chk_skin_color_1,
                R.id.nr_adm_ass_chk_skin_color_2,
                R.id.nr_adm_ass_chk_skin_color_3,
                R.id.nr_adm_ass_chk_skin_color_4),
        // 지남력 (있음, 없음, 시간, 장소, 사람 순서)
        new Tv95Column("css", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_0,
                R.id.nr_adm_ass_chk_css_1,
                R.id.nr_adm_ass_chk_css_sub_0,
                R.id.nr_adm_ass_chk_css_sub_1,
                R.id.nr_adm_ass_chk_css_sub_2),
        // 의식상태 (명료, 혼돈, 반의식, 무의식 순서)
        new Tv95Column("css_st", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_st_0,
                R.id.nr_adm_ass_chk_css_st_1,
                R.id.nr_adm_ass_chk_css_st_2,
                R.id.nr_adm_ass_chk_css_st_3),
        // 의사소통 (원만함, 곤란함, 불가능, 기타언어장애 순서)
        new Tv95Column("css_comm", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_comm_0,
                R.id.nr_adm_ass_chk_css_comm_1,
                R.id.nr_adm_ass_chk_css_comm_2,
                R.id.nr_adm_ass_chk_css_comm_3),
        // 정서상태 (안정, 불안, 슬픔, 분노, 우울, 기타 순서)
        new Tv95Column("css_emotion", ColumnFormat.PACKED,
                R.id.nr_adm_ass_chk_css_emotion_0,
                R.id.nr_adm_ass_chk_css_emotion_1,
                R.id.nr_adm_ass_chk_css_emotion_2,
                R.id.nr_adm_ass_chk_css_emotion_3,
                R.id.nr_adm_ass_chk_css_emotion_4,
                R.id.nr_adm_ass_chk_css_emotion_5),
        // 대변 (횟수, 색깔, 설사, 변비, 동통, 다른 포함물, 기타 순서)
        new Tv95Column("stool", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_stool_0,
                R.id.nr_adm_ass_txt_stool_1,
                R.id.nr_adm_ass_txt_stool_2,
                R.id.nr_adm_ass_txt_stool_3,
                R.id.nr_adm_ass_txt_stool_4,
                R.id.nr_adm_ass_txt_stool_5,
                R.id.nr_adm_ass_txt_stool_6),
        // 소변 (횟수, 양, 색깔, 냄새, 긴급뇨의, 실금, 동통, 작열감, 기타 순서)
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
        // 수면상태 (수면시간, 수면장애, 수면을 돕는 법 순서)
        new Tv95Column("sleep", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_sleep_0,
                R.id.nr_adm_ass_txt_sleep_1,
                R.id.nr_adm_ass_txt_sleep_2),
        // 음주 (양, 기간 순서)
        new Tv95Column("algol", ColumnFormat.PACKED,
                R.id.nr_adm_ass_txt_algol_0,
                R.id.nr_adm_ass_txt_algol_1),
        // 흡연
        new Tv95Column("smoking", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_smoking),
        // 대피유형 (0 = A 들것 사용, 1 = B 부축하거나 업어서, 2 = C 걸어서)
        new Tv95Column("evacuate", ColumnFormat.CHOICE,
                R.id.nr_adm_ass_chk_evacuate_0,
                R.id.nr_adm_ass_chk_evacuate_1,
                R.id.nr_adm_ass_chk_evacuate_2),
        // 채혈금지 (0 = 왼쪽, 1 = 우측)
        new Tv95Column("bloodban", ColumnFormat.CHOICE,
                R.id.nr_adm_ass_chk_bloodban_0,
                R.id.nr_adm_ass_chk_bloodban_1),
        // 정보제공자
        new Tv95Column("svc_nm", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_svc_nm),
        // 작성자 ID
        new Tv95Column("empid", ColumnFormat.TEXT, R.id.nr_adm_ass_txt_empid)
    };

    private static final int[] DEFAULT_CHECKED_CONTROLS = {
            R.id.nr_adm_ass_chk_ad_path_0,
            R.id.nr_adm_ass_chk_ad_method_0,
            R.id.nr_adm_ass_chk_old_ill_5,
            R.id.nr_adm_ass_chk_fhx_5,
            R.id.nr_adm_ass_chk_med_st_0,
            R.id.nr_adm_ass_chk_c_food_0,
            R.id.nr_adm_ass_chk_c_anti_0,
            R.id.nr_adm_ass_chk_pregnancy_0,
            R.id.nr_adm_ass_chk_respirator_0,
            R.id.nr_adm_ass_chk_dong_0,
            R.id.nr_adm_ass_chk_paralysis_0,
            R.id.nr_adm_ass_chk_deformaition_0,
            R.id.nr_adm_ass_chk_sight_0,
            R.id.nr_adm_ass_chk_hearing_0,
            R.id.nr_adm_ass_chk_skin_st_0,
            R.id.nr_adm_ass_chk_skin_color_0,
            R.id.nr_adm_ass_chk_css_0,
            R.id.nr_adm_ass_chk_css_st_0,
            R.id.nr_adm_ass_chk_css_comm_0,
            R.id.nr_adm_ass_chk_css_emotion_0
    };

    private String mPid;
    private String mBededt;
    private View mNewAssessmentLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState, R.layout.nr_adm_ass_screen, "닫기");
        mPid = getIntent().getStringExtra("pid");
        mBededt = getIntent().getStringExtra("bededt");
        TextView patientInfo = findViewById(R.id.patientInfoTextView);
        patientInfo.setText(getIntent().getStringExtra("patientinfo"));
        mNewAssessmentLabel = findViewById(R.id.nr_adm_ass_new_label);
        if (savedInstanceState != null && savedInstanceState.getBoolean("newAssessmentVisible")) {
            mNewAssessmentLabel.setVisibility(View.VISIBLE);
        }
        setQueryButton(true);
        setButton2(true, "저장", BUTTON_TYPE_SAVE);
        findViewById(R.id.nr_adm_ass_search_author).setOnClickListener(view -> {
            TextView authorId = findViewById(R.id.nr_adm_ass_txt_empid);
            Intent intent = new Intent(this, CommonCode.class);
            intent.putExtra("mode", CommonCode.EMP_CODE);
            intent.putExtra("default", authorId.getText().toString());
            startActivityForResult(intent, CommonCode.EMP_CODE);
        });
        allowAtMostOneChecked(findViewById(R.id.nr_adm_ass_ad_path_group));
        allowAtMostOneChecked(findViewById(R.id.nr_adm_ass_ad_method_group));
        configureExclusiveChoices();

        if (Build.VERSION.SDK_INT >= 35) {
            View screen = findViewById(R.id.nr_adm_ass_screen);
            screen.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(insets.left, 0, insets.right, insets.bottom);
                return windowInsets;
            });
        }

        if (savedInstanceState == null) {
            findViewById(R.id.nr_adm_ass_form).requestFocus();
            queryAssessment();
        }
    }

    @Override
    public void onClickQueryButton(View view) {
        queryAssessment();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CommonCode.EMP_CODE || resultCode != RESULT_OK || data == null) {
            return;
        }

        String authorId = data.getStringExtra("code");
        String authorName = data.getStringExtra("codenm");
        if (authorId == null || authorId.trim().isEmpty() || authorName == null) {
            return;
        }

        ((TextView) findViewById(R.id.nr_adm_ass_txt_empid)).setText(authorId.trim());
        ((TextView) findViewById(R.id.nr_adm_ass_txt_empnm)).setText(authorName.trim());
    }

    private void queryAssessment() {
        if (!canSendRequest()) {
            return;
        }

        HashMap<String, String> params = new HashMap<>();
        params.put("hospitalid", Uri.encode(getHospitalId()));
        params.put("userid", Uri.encode(getUserId()));
        params.put("pid", Uri.encode(mPid));
        params.put("bededt", Uri.encode(mBededt));
        params.put("mode", "18");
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
        HashMap<String, String> params = new HashMap<>();
        params.put("hospitalid", getHospitalId());
        params.put("userid", getUserId());
        params.put("pid", mPid);
        params.put("bededt", mBededt);
        params.put("mode", "19");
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

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("newAssessmentVisible", mNewAssessmentLabel.getVisibility() == View.VISIBLE);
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
            if (response == null || response.trim().isEmpty()) {
                throw new JSONException("Empty assessment response");
            }
            ResultSetHelper records = new ResultSetHelper(response,
                    EmrSettingsUtil.getMaskYn(getBaseContext()));
            int returnCode = records.getReturnCode();
            if (returnCode < 0) {
                showSimpleDialog(records.getReturnDesc());
                return;
            }
            if (returnCode == 0) {
                displayAssessment(null);
                mNewAssessmentLabel.setVisibility(View.VISIBLE);
                showToastText(getString(R.string.no_data_message));
                return;
            }

            String pid = records.getString(0, "pid").trim();
            String bededt = records.getString(0, "bededt").trim().replace("-", "");
            if (!mPid.trim().equals(pid) || !mBededt.trim().replace("-", "").equals(bededt)) {
                showSimpleDialog("조회 결과의 환자 ID 또는 입원일이 선택한 환자와 일치하지 않습니다.");
                return;
            }

            displayAssessment(records);
            mNewAssessmentLabel.setVisibility(View.GONE);
            showToastText("조회되었습니다.", true);
        } catch (JSONException e) {
            showSimpleDialog("간호정보조사지 조회 응답 형식이 올바르지 않습니다." + e.getLocalizedMessage());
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
            showSaveSuccess();
            return;
        }
        if (result.startsWith("[")) {
            try {
                JSONObject status = new JSONArray(result).getJSONArray(0).getJSONObject(0);
                if (status.getInt("return_code") > 0) {
                    showSaveSuccess();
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

    private void showSaveSuccess() {
        mNewAssessmentLabel.setVisibility(View.GONE);
        showSimpleDialog(R.string.save_success);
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

        if (records == null) {
            for (int controlId : DEFAULT_CHECKED_CONTROLS) {
                values.put(controlId, "1");
            }
            values.put(R.id.nr_adm_ass_txt_empid, getUserId());
            values.put(R.id.nr_adm_ass_txt_empnm, EmrSettingsUtil.getUserName(getBaseContext()));
        }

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
                choice = Integer.toString(i);
            }
        }
        return choice;
    }

    private void configureExclusiveChoices() {
        excludeOnClick(R.id.nr_adm_ass_chk_old_ill_5,
                R.id.nr_adm_ass_chk_old_ill_0,
                R.id.nr_adm_ass_chk_old_ill_1,
                R.id.nr_adm_ass_chk_old_ill_2,
                R.id.nr_adm_ass_chk_old_ill_3,
                R.id.nr_adm_ass_chk_old_ill_4);
        excludeOnClick(R.id.nr_adm_ass_chk_fhx_5,
                R.id.nr_adm_ass_chk_fhx_0,
                R.id.nr_adm_ass_chk_fhx_1,
                R.id.nr_adm_ass_chk_fhx_2,
                R.id.nr_adm_ass_chk_fhx_3,
                R.id.nr_adm_ass_chk_fhx_4);

        excludeOnClick(R.id.nr_adm_ass_chk_med_st_0, R.id.nr_adm_ass_chk_med_st_1);
        excludeOnClick(R.id.nr_adm_ass_chk_c_food_0, R.id.nr_adm_ass_chk_c_food_1);
        excludeOnClick(R.id.nr_adm_ass_chk_pregnancy_0, R.id.nr_adm_ass_chk_pregnancy_1);
        excludeOnClick(R.id.nr_adm_ass_chk_deformaition_0, R.id.nr_adm_ass_chk_deformaition_1);

        for (Tv95Column column : TV95_COLUMNS) {
            switch (column.name) {
                case "c_anti":
                case "respirator":
                case "dong":
                case "paralysis":
                case "sight":
                case "css":
                case "skin_st":
                case "hearing":
                    configureChoiceWithDetails(column.controls);
                    break;
                case "evacuate":
                case "bloodban":
                case "css_emotion":
                case "css_comm":
                case "css_st":
                case "skin_color":
                    allowAtMostOneOnClick(column.controls);
                    break;
            }
        }
    }

    private void excludeOnClick(int exclusiveId, int... alternativeIds) {
        CheckBox exclusive = findViewById(exclusiveId);
        exclusive.setOnClickListener(view -> {
            if (exclusive.isChecked()) {
                for (int id : alternativeIds) {
                    CheckBox alternative = findViewById(id);
                    alternative.setChecked(false);
                }
            }
        });
        for (int id : alternativeIds) {
            CheckBox alternative = findViewById(id);
            alternative.setOnClickListener(view -> {
                if (alternative.isChecked()) {
                    exclusive.setChecked(false);
                }
            });
        }
    }

    private void allowAtMostOneOnClick(int[] controlIds) {
        View.OnClickListener listener = view -> {
            if (!((CheckBox) view).isChecked()) {
                return;
            }
            for (int id : controlIds) {
                if (id != view.getId()) {
                    CheckBox other = findViewById(id);
                    other.setChecked(false);
                }
            }
        };
        for (int id : controlIds) {
            findViewById(id).setOnClickListener(listener);
        }
    }

    private void configureChoiceWithDetails(int[] controlIds) {
        // 이 그룹들은 두 번째 체크박스에 세부 항목이 연결된다.
        CheckBox opposite = findViewById(controlIds[0]);
        CheckBox parent = findViewById(controlIds[1]);
        parent.setOnClickListener(view -> {
            if (parent.isChecked()) {
                opposite.setChecked(false);
            } else {
                clearDetailChecks(controlIds);
            }
        });
        opposite.setOnClickListener(view -> {
            if (opposite.isChecked()) {
                parent.setChecked(false);
                clearDetailChecks(controlIds);
            }
        });
    }

    private void clearDetailChecks(int[] controlIds) {
        for (int i = 2; i < controlIds.length; i++) {
            CheckBox detail = findViewById(controlIds[i]);
            detail.setChecked(false);
        }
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
