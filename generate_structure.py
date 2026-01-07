"""
Generate detailed folder and file structure for Discipline App repository
"""
import os
from pathlib import Path
from datetime import datetime

def generate_structure(root_path, output_file, ignore_patterns=None):
    """Generate folder structure as markdown"""
    if ignore_patterns is None:
        ignore_patterns = [
            '.git', '.gradle', 'build', '.idea', '__pycache__', 
            'node_modules', '.cxx', 'intermediates', 'generated',
            'caches', 'transforms', '.gemini'
        ]
    
    root = Path(root_path)
    lines = []
    lines.append(f"# Discipline App - Complete File Structure")
    lines.append(f"\n> Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    lines.append(f"\n> Root: `{root_path}`\n")
    lines.append("```")
    
    file_count = 0
    dir_count = 0
    
    def should_ignore(path):
        for pattern in ignore_patterns:
            if pattern in str(path):
                return True
        return False
    
    def tree(directory, prefix=""):
        nonlocal file_count, dir_count
        
        try:
            entries = sorted(directory.iterdir(), key=lambda x: (not x.is_dir(), x.name.lower()))
        except PermissionError:
            return
        
        # Filter out ignored patterns
        entries = [e for e in entries if not should_ignore(e)]
        
        for i, entry in enumerate(entries):
            is_last = (i == len(entries) - 1)
            connector = "└── " if is_last else "├── "
            
            if entry.is_dir():
                dir_count += 1
                lines.append(f"{prefix}{connector}{entry.name}/")
                extension = "    " if is_last else "│   "
                tree(entry, prefix + extension)
            else:
                file_count += 1
                size = entry.stat().st_size
                size_str = format_size(size)
                lines.append(f"{prefix}{connector}{entry.name} ({size_str})")
    
    def format_size(size):
        if size < 1024:
            return f"{size} B"
        elif size < 1024 * 1024:
            return f"{size/1024:.1f} KB"
        else:
            return f"{size/(1024*1024):.1f} MB"
    
    lines.append(f"{root.name}/")
    tree(root)
    lines.append("```")
    
    # Summary
    lines.append(f"\n## 📊 Summary")
    lines.append(f"- **Total Directories:** {dir_count}")
    lines.append(f"- **Total Files:** {file_count}")
    
    # Key directories breakdown
    lines.append(f"\n## 📁 Key Directories\n")
    
    key_dirs = [
        ("mobile/app/src/main/java/com/disciplin/app", "Main source code"),
        ("mobile/app/src/main/java/com/disciplin/app/data", "Data managers"),
        ("mobile/app/src/main/java/com/disciplin/app/ui", "UI screens"),
        ("mobile/app/src/main/java/com/disciplin/app/service", "Background services"),
        ("mobile/app/src/main/res", "Resources"),
    ]
    
    for dir_path, desc in key_dirs:
        full_path = root / dir_path
        if full_path.exists():
            count = sum(1 for _ in full_path.rglob('*') if _.is_file() and not should_ignore(_))
            lines.append(f"- `{dir_path}` - {desc} ({count} files)")
    
    # File types breakdown
    lines.append(f"\n## 📝 File Types\n")
    
    extensions = {}
    for file in root.rglob('*'):
        if file.is_file() and not should_ignore(file):
            ext = file.suffix.lower() or '(no ext)'
            extensions[ext] = extensions.get(ext, 0) + 1
    
    for ext, count in sorted(extensions.items(), key=lambda x: -x[1])[:15]:
        lines.append(f"- `{ext}`: {count} files")
    
    # Write output
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines))
    
    print(f"Structure generated: {output_file}")
    print(f"Directories: {dir_count}, Files: {file_count}")

if __name__ == "__main__":
    root = r"c:\Users\kaush\Downloads\ProjectsCode\disciplin app"
    output = os.path.join(root, "FILE_STRUCTURE.md")
    generate_structure(root, output)
