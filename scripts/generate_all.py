# -*- coding: utf-8 -*-
"""
Main generator script to compile and write all 32 translated READMEs.
"""

import os
import sys

from template import generate_readme, NAV_ITEMS
from data_group1 import DATA_GROUP1
from data_group2 import DATA_GROUP2
from data_group3 import DATA_GROUP3
from data_group4 import DATA_GROUP4
from data_group5 import DATA_GROUP5
from data_group6 import DATA_GROUP6
from data_group7 import DATA_GROUP7
from data_group8 import DATA_GROUP8

# Combine all dictionaries
ALL_DATA = {}
for g in [DATA_GROUP1, DATA_GROUP2, DATA_GROUP3, DATA_GROUP4, DATA_GROUP5, DATA_GROUP6, DATA_GROUP7, DATA_GROUP8]:
    ALL_DATA.update(g)

RTL_LANGS = {"ar", "he", "ur", "fa"}

# Image filename mapping for special cases
IMG_MAP = {
    "de_AT": "home_de_at.jpg",
    "nl_BE": "home_nl_be.jpg",
}

def main():
    print(f"Total languages in ALL_DATA: {len(ALL_DATA)}")
    
    # Check that all non-English languages in NAV_ITEMS are present
    missing = []
    for code, label, filename in NAV_ITEMS:
        if code == "en":
            continue
        if code not in ALL_DATA:
            missing.append(code)
    
    if missing:
        print(f"ERROR: Missing translations for: {missing}")
        sys.exit(1)
        
    print("All 32 localized languages are present in dataset.")
    
    # Generate each file
    generated_count = 0
    for code, label, filename in NAV_ITEMS:
        if code == "en":
            continue
        
        is_rtl = code in RTL_LANGS
        home_img = IMG_MAP.get(code, f"home_{code}.jpg")
        
        # Verify image exists in docs/screenshots/
        img_path = os.path.join("docs", "screenshots", home_img)
        if not os.path.exists(img_path):
            print(f"WARNING: Image {img_path} not found for {code}!")
        
        data = ALL_DATA[code]
        content = generate_readme(code, is_rtl, home_img, data)
        
        with open(filename, "w", encoding="utf-8") as f:
            f.write(content)
            
        print(f"Wrote {filename} ({label}) - Title: {data['title']}")
        generated_count += 1
        
    print(f"Successfully generated all {generated_count} README files!")

if __name__ == "__main__":
    main()
