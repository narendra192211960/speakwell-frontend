$files = "activity_personal_info.xml", "activity_offline.xml", "activity_notifications.xml", "activity_help.xml", "activity_exercise.xml", "activity_change_phone_number.xml", "activity_change_password.xml", "activity_practice.xml", "activity_privacy.xml", "activity_achievements.xml"
foreach ($f in $files) {
    $path = "c:\Users\ambat\AndroidStudioProjects\speakwell\app\src\main\res\layout\$f"
    if (Test-Path $path) {
        $content = Get-Content $path -Raw
        $idx = $content.IndexOf('id="@+id/llNavProfile"')
        if ($idx -ne -1) {
            $end_idx = $content.IndexOf('</LinearLayout>', $idx)
            if ($end_idx -ne -1) {
                $end_len = '</LinearLayout>'.Length
                $block = $content.Substring($idx, $end_idx - $idx + $end_len)
                $new_block = $block.Replace('@drawable/ic_person', '@drawable/ic_settings').Replace('"Profile"', '"Settings"')
                $content = $content.Substring(0, $idx) + $new_block + $content.Substring($end_idx + $end_len)
                Set-Content -Path $path -Value $content -Encoding UTF8
            }
        }
    }
}
