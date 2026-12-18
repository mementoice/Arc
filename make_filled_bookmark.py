with open("app/src/main/res/drawable/lucide_bookmark.xml", "r") as f:
    content = f.read()

filled_content = content.replace(
    'android:strokeColor="#FF000000"',
    'android:fillColor="#FF000000"\n        android:strokeColor="#FF000000"'
)

with open("app/src/main/res/drawable/lucide_bookmark_filled.xml", "w") as f:
    f.write(filled_content)

print("Generated lucide_bookmark_filled.xml")
