$files = Get-ChildItem -Path "c:\Users\ambat\AndroidStudioProjects\speakwell\app\src\main\res\layout\" -Filter "*.xml"
foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw
    $idx = $content.IndexOf('id="@+id/llNavProfile"')
    if ($idx -ne -1) {
        $end_idx = $content.IndexOf('</LinearLayout>', $idx)
        if ($end_idx -ne -1) {
            $end_len = '</LinearLayout>'.Length
            $block = $content.Substring($idx, $end_idx - $idx + $end_len)
            if ($block -match 'ic_person' -and $block -match '>Profile<') {
                $new_block = $block -replace '@drawable/ic_person', '@drawable/ic_settings' -replace '>Profile<', '>Settings<' -replace '"Profile"', '"Settings"'
                $content = $content.Substring(0, $idx) + $new_block + $content.Substring($end_idx + $end_len)
                Set-Content -Path $file.FullName -Value $content -Encoding UTF8
                Write-Output "Updated $($file.Name)"
            }
        }
    }
}
