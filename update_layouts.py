import os
import glob
import re

files = glob.glob(r'c:\Users\ambat\AndroidStudioProjects\speakwell\app\src\main\res\layout\*.xml')
for file in files:
    with open(file, 'r', encoding='utf-8') as f:
        content = f.read()

    idx = content.find('id="@+id/llNavProfile"')
    if idx != -1:
        end_idx = content.find('</LinearLayout>', idx)
        if end_idx != -1:
            block = content[idx:end_idx]
            new_block = block.replace('@drawable/ic_person', '@drawable/ic_settings').replace('>Profile<', '>Settings<').replace('"Profile"', '"Settings"')
            content = content[:idx] + new_block + content[end_idx:]
            
            with open(file, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f'Updated bottom nav in {file}')
