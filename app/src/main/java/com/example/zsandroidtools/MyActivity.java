package com.example.zsandroidtools;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyActivity extends AppCompatActivity {
    TableLayout tableLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 隐藏标题栏
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_my);  // 绑定布局
        tableLayout = findViewById(R.id.tableLayout);

        Map<String, String> apps = getAllUserApp();
        apps.forEach((packageName, appLabel) -> {
            //不要禁用本身
            //不要禁用Magisk
            if((!appLabel.equals("ZsAndroidTools"))&&(!appLabel.equals("Magisk"))){
                //将当前启用的放在最顶端
                if(isEnabled(packageName)){
                    tableLayout.addView(getAppUI(packageName, appLabel),0);
                }else {
                    tableLayout.addView(getAppUI(packageName, appLabel));
                }
            }
        });
    }


    public TableRow fun(String packageName, String appLabel) {
        TableRow tableRow = new TableRow(this);
        // 设置宽高（MATCH_PARENT 宽度，高度自动包裹内容）
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tableRow.setLayoutParams(params);

        //图标
        {
            ImageView imageView = new ImageView(this);
            imageView.setLayoutParams(new TableRow.LayoutParams(200, 200));
            imageView.setImageDrawable(getAppIcon(packageName));
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tableRow.addView(imageView);
        }

        //应用名
        {
            TextView textView = new TextView(this);
            textView.setText(appLabel);
            tableRow.addView(textView);
        }


        // 创建按钮
        {
            Button button = new Button(this);
            boolean isEnabled = isEnabled(packageName);
            if (isEnabled) {
                button.setText("禁用");
            } else {
                button.setText("启用");
            }
            // 设置点击事件
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {//这个传入的View实例就是这个Button实例本身
                    Button b = (Button) v;
                    if (b.getText() == "禁用") {
                        disable(packageName);
                        b.setText("启用");
                    } else {
                        enable(packageName);
                        b.setText("禁用");
                    }
                }
            });
            tableRow.addView(button);
        }
        return tableRow;
    }




    public TableRow getAppUI(String packageName, String appLabel) {
        TableRow tableRow = new TableRow(this);
        // 设置宽高（MATCH_PARENT 宽度，高度自动包裹内容）
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tableRow.setLayoutParams(params);

        //图标
        {
            ImageView imageView = new ImageView(this);
            imageView.setLayoutParams(new TableRow.LayoutParams(200, 200));
            imageView.setImageDrawable(getAppIcon(packageName));
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tableRow.addView(imageView);
        }

        //应用名
        {
            TextView textView = new TextView(this);
            textView.setText(appLabel);
            tableRow.addView(textView);
        }


        // 创建按钮
        {
            Button button = new Button(this);
            boolean isEnabled = isEnabled(packageName);
            if (isEnabled) {
                button.setText("禁用");
            } else {
                button.setText("启用");
            }
            // 设置点击事件
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {//这个传入的View实例就是这个Button实例本身
                    Button b = (Button) v;
                    if (b.getText() == "禁用") {
                        disable(packageName);
                        b.setText("启用");
                    } else {
                        enable(packageName);
                        b.setText("禁用");
                    }
                }
            });
            tableRow.addView(button);
        }
        return tableRow;
    }

    /**
     * 获取全部应用的名称和包名，不包括系统应用
     *
     * @return <包名, 应用名>
     */
    public Map<String, String> getAllUserApp() {
        Map<String, String> re = new HashMap<>();
        PackageManager pm = getPackageManager();
        List<PackageInfo> allPackages = pm.getInstalledPackages(0);
        for (PackageInfo packageInfo : allPackages) {
            ApplicationInfo appInfo = packageInfo.applicationInfo;
            // 过滤系统应用
            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                String packageName = packageInfo.packageName;
                String appLabel = pm.getApplicationLabel(appInfo).toString();
                re.put(packageName, appLabel);
            }
        }
        return re;
    }


    /**
     * 判断应用是否启用
     *
     * @param packageName 包名
     * @return 是否启用
     */
    public boolean isEnabled(String packageName) {
        PackageManager pm = getPackageManager();
        int state = pm.getApplicationEnabledSetting(packageName);
        boolean isEnabled = (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
        return isEnabled;
    }

    /**
     * 获取应用的图标
     *
     * @param packageName 包名
     * @return 图标
     */
    public Drawable getAppIcon(String packageName) {
        PackageManager pm = getPackageManager();
        try {
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            Drawable icon = pm.getApplicationIcon(appInfo);
            return icon;
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 禁用应用
     *
     * @param packageName 包名
     */
    public static void disable(String packageName) {
        execute_a_Linux_command_as_su("pm disable " + packageName);
    }

    /**
     * 启用应用
     *
     * @param packageName 包名
     */
    public static void enable(String packageName) {
        execute_a_Linux_command_as_su("pm enable " + packageName);
    }

    /**
     * @param command 例如截屏命令：screencap -p /sdcard/sreenshot1.png
     * @return 命令的执行结果
     */
    public static String execute_a_Linux_command_as_su(String command) {

        try {

            String result;
            Process process = Runtime.getRuntime().exec("su");//只有系统root之后才能运行这个命令，初次运行这个命令会请求权限
            //这里的输入和输出是相对与这个java程序来说的，而不是process
            DataOutputStream MyDataOutputStream = new DataOutputStream(process.getOutputStream());
            InputStream inputStream = process.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader MyBufferedReader = new BufferedReader(inputStreamReader);
            MyDataOutputStream.writeBytes(command + "\n");
            MyDataOutputStream.flush();
            MyDataOutputStream.writeBytes("exit\n");
            MyDataOutputStream.flush();
            //安卓好像最多支持java8,只有新版java9支持readAllBytes()，下面是把流读完
            int temp;
            ArrayList<Byte> myBytearrayList = new ArrayList<>();
            while ((temp = inputStream.read()) != -1) {
                myBytearrayList.add((byte) (temp));
            }
            Byte[] myByteArray = myBytearrayList.toArray(new Byte[0]);
            byte[] mybyteArray = new byte[myByteArray.length];
            for (int i = 0; i < myByteArray.length; i++) {
                mybyteArray[i] = myByteArray[i];
            }
            //用基础ASCII
            result = new String(mybyteArray, StandardCharsets.US_ASCII);
            process.waitFor();
            MyDataOutputStream.close();
            MyBufferedReader.close();
            return result;
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
        return null;
    }
}

