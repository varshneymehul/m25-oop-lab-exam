#!/usr/bin/env python3
"""
OOP Lab Exam Task File Generator and Compiler
Generates task-specific java files from student submissions and checks compilation.
"""

import re
import subprocess
import json
import os
import shutil
from pathlib import Path
from typing import Dict, List, Tuple, Any, Optional
import tempfile

# --- Configuration for Questions and Tasks ---
# Regexes now only need to match the START of the method (Signature + opening brace)
QUESTION_CONFIG = {
    "question_1": {
        "file_name": "FileManager.java",
        "solution_path": "question_1/FileManager.java",
        "tasks": {
            "task_1": {
                "start_regex": r"public\s+void\s+appendToFile\s*\(\s*String\s+data\s*\)\s*\{"
            },
            "task_2": {
                "start_regex": r"public\s+void\s+deleteFromFile\s*\(\s*String\s+lineToDelete\s*\)\s*\{"
            },
            "task_3": {
                "start_regex": r"public\s+void\s+displayFileContents\s*\(\s*\)\s*\{"
            },
            "task_4": {
                # Matches the inner run method of AppendThread
                "start_regex": r"public\s+static\s+class\s+AppendThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{"
            },
            "task_5": {
                # Matches the inner run method of DeleteThread
                "start_regex": r"public\s+static\s+class\s+DeleteThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{"
            },
        },
    },
    "question_2": {
        "file_name": "TheaterBookingService.java",
        "solution_path": "question_2/TheaterBookingService.java",
        "tasks": {
            "task_1": {
                "start_regex": r"public\s+TheaterBookingService\s*\(\s*int\s+totalSeats\s*\)\s*\{"
            },
            "task_2": {
                "start_regex": r"public\s+static\s+class\s+StudentBookingThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{"
            },
            "task_3": {
                "start_regex": r"public\s+static\s+class\s+StudentCancellationThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{"
            },
            "task_4": {
                "start_regex": r"public\s+static\s+class\s+BookingAgentThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{"
            },
        },
    },
}

HEADER_REGEX = r"/\*\*[\s\S]*?\*/"

class BatchCompiler:
    def __init__(
        self, student_solutions_dir: str, solution_base_dirs: List[str], output_dir: str
    ):
        self.student_solutions_dir = student_solutions_dir
        self.solution_base_dirs = solution_base_dirs
        self.output_dir = output_dir
        self.temp_dir = tempfile.mkdtemp()

        # Verify solution template paths
        for q_id, q_config in QUESTION_CONFIG.items():
            if not os.path.exists(q_config["solution_path"]):
                raise FileNotFoundError(
                    f"Solution template not found: {q_config['solution_path']}"
                )

    def read_file(self, filepath: str) -> str:
        try:
            with open(filepath, "r", encoding="utf-8") as f:
                return f.read()
        except Exception as e:
            print(f"  Error reading file {filepath}: {e}")
            return ""

    def write_file(self, filepath: str, content: str):
        try:
            os.makedirs(os.path.dirname(filepath), exist_ok=True)
            with open(filepath, "w", encoding="utf-8") as f:
                f.write(content)
        except Exception as e:
            print(f"  Error writing file {filepath}: {e}")

    def get_student_directories(self) -> List[str]:
        student_dirs = []
        if os.path.exists(self.student_solutions_dir):
            for item in os.listdir(self.student_solutions_dir):
                item_path = os.path.join(self.student_solutions_dir, item)
                if os.path.isdir(item_path) and not item.startswith("."):
                    student_dirs.append(item)
        return student_dirs

    def find_student_java_files(self, student_dir: str) -> Dict[str, str]:
        student_path = os.path.join(self.student_solutions_dir, student_dir)
        files_found = {}
        fm_key = "FileManager.java"
        tbs_key = "TheaterBookingService.java"
        
        if not os.path.isdir(student_path):
            print(f"  [Error] Student directory not found: {student_path}")
            return files_found

        try:
            for file_name in os.listdir(student_path):
                if not file_name.endswith(".java"):
                    continue
                
                full_file_path = os.path.join(student_path, file_name)
                
                # Partial match check
                if "FileManager" in file_name and fm_key not in files_found:
                    files_found[fm_key] = full_file_path
                if "TheaterBookingService" in file_name and tbs_key not in files_found:
                    files_found[tbs_key] = full_file_path
                    
                if fm_key in files_found and tbs_key in files_found:
                    break
        except Exception as e:
            print(f"  [Error] Failed to read directory {student_path}: {e}")

        return files_found

    def create_output_structure(self, student_id: str) -> str:
        student_output_dir = os.path.join(self.output_dir, student_id)
        os.makedirs(student_output_dir, exist_ok=True)
        return student_output_dir

    def extract_student_info(self, content: str) -> Dict[str, str]:
        """Extract student information from the file header with robust regex"""
        info = {
            "name": "Not Provided",
            "id_number": "Not Provided",
            "lab_number": "Not Provided",
            "system_number": "Not Provided",
        }
        # Robust regex to stop at newlines or *
        name_match = re.search(r"Name:\s*([^*\r\n]*)", content)
        id_match = re.search(r"ID Number:\s*([^*\r\n]*)", content)
        lab_match = re.search(r"Lab Number:\s*([^*\r\n]*)", content)
        system_match = re.search(r"System Number:\s*([^*\r\n]*)", content)

        if name_match and name_match.group(1).strip():
            info["name"] = name_match.group(1).strip()
        if id_match and id_match.group(1).strip():
            info["id_number"] = id_match.group(1).strip()
        if lab_match and lab_match.group(1).strip():
            info["lab_number"] = lab_match.group(1).strip()
        if system_match and system_match.group(1).strip():
            info["system_number"] = system_match.group(1).strip()
        return info

    def format_student_header(self, info: Dict[str, str]) -> str:
        return f"""/**
 * PLEASE DO NOT FORGET TO FILL IN THE FOLLOWING FIELDS:
 * Name: {info.get('name', '')}
 * ID Number: {info.get('id_number', '')}
 * Lab Number: {info.get('lab_number', '')}
 * System Number: {info.get('system_number', '')}
*/"""

    def get_method_body(self, content: str, start_regex: str) -> Optional[Tuple[str, int, int]]:
        """
        Finds the method defined by start_regex and extracts its body using brace counting.
        Returns: (full_match_string_including_signature, start_index_in_file, end_index_in_file)
        or None if not found.
        """
        match = re.search(start_regex, content, re.DOTALL)
        if not match:
            return None
        
        start_index = match.start()
        open_brace_index = match.end() - 1 # Regex ends with {
        
        # Verify regex actually ended with {
        if content[open_brace_index] != '{':
             # Fallback if regex didn't strictly end with { (shouldn't happen with our config)
             return None

        # Brace counting
        balance = 1
        current_index = open_brace_index + 1
        length = len(content)
        
        while current_index < length and balance > 0:
            char = content[current_index]
            if char == '{':
                balance += 1
            elif char == '}':
                balance -= 1
            current_index += 1
            
        if balance == 0:
            # Found matching closing brace
            # match.group(0) is the signature line.
            # content[open_brace_index:current_index] is the body block "{ ... }"
            full_block = content[start_index:current_index]
            return full_block, start_index, current_index
        
        return None

    def check_implemented(self, code_block: Optional[str]) -> bool:
        if not code_block:
            return False
        # code_block includes the signature. We want to check inside the braces.
        # Find the first {
        first_brace = code_block.find('{')
        if first_brace == -1: return False
        
        inner_code = code_block[first_brace+1 : -1] # strip outer {}
        
        no_single_comments = re.sub(r"//.*", "", inner_code)
        no_multi_comments = re.sub(r"/\*[\s\S]*?\*/", "", no_single_comments)
        return len(no_multi_comments.strip()) > 5

    def create_task_file(
        self,
        solution_content: str,
        student_code_block: str, # The full replacement block (sig + body)
        task_start_regex: str,
        student_info: Dict[str, str],
        original_class_name: str,
        new_class_name: str
    ) -> str:
        """Create a complete Java file with replaced header, implementation, and class names"""

        # 1. Generate the header
        header_comment = self.format_student_header(student_info)

        # 2. Replace Header (Count=1)
        content_with_header = re.sub(
            HEADER_REGEX, header_comment, solution_content, count=1, flags=re.DOTALL
        )
        
        # 3. Replace the task implementation in the solution template
        # We use get_method_body to find exactly where the template's method starts and ends
        template_match = self.get_method_body(content_with_header, task_start_regex)
        
        if not template_match:
            print(f"  [Error] Could not find method to replace in template using regex: {task_start_regex}")
            final_content = content_with_header
        else:
            _, start_idx, end_idx = template_match
            
            # Construct new file: Before Method + Student Code + After Method
            final_content = (
                content_with_header[:start_idx] +
                student_code_block +
                content_with_header[end_idx:]
            )

        # 4. Rename the Class and Constructor globally
        final_content = final_content.replace(original_class_name, new_class_name)

        return final_content

    def compile_file(self, java_file: str) -> Tuple[bool, Optional[str]]:
        try:
            java_dir = os.path.dirname(java_file)
            java_filename = os.path.basename(java_file)
            if not java_dir:
                java_dir = "."

            compile_result = subprocess.run(
                ["javac", java_filename],
                capture_output=True,
                text=True,
                timeout=10,
                cwd=java_dir,
            )
            if compile_result.returncode != 0:
                error_message = compile_result.stderr.replace(java_filename, java_file)
                return False, error_message
            return True, None
        except subprocess.TimeoutExpired:
            return False, "Compilation timeout"
        except Exception as e:
            return False, str(e)

    def update_info_if_better(self, target_info: Dict[str, str], source_info: Dict[str, str]):
        for key in target_info:
            if (target_info[key] in ["Not Provided", ""]) and (source_info.get(key) not in ["Not Provided", "", None]):
                target_info[key] = source_info[key]

    def process_student(self, student_id: str) -> Optional[Dict[str, Any]]:
        print(f"Processing student: {student_id}")

        student_files = self.find_student_java_files(student_id)
        if not student_files:
            print(f"  No Java files found for {student_id}")
            return None

        student_output_dir = self.create_output_structure(student_id)
        
        # --- Step 1: Aggregate Student Info ---
        master_student_info = {
            "name": "Not Provided", "id_number": "Not Provided",
            "lab_number": "Not Provided", "system_number": "Not Provided",
        }
        
        file_contents = {}
        
        # Read files and update info
        for q_key in ["question_1", "question_2"]:
            fname_key = QUESTION_CONFIG[q_key]["file_name"]
            if fname_key in student_files:
                content = self.read_file(student_files[fname_key])
                file_contents[fname_key] = content
                info = self.extract_student_info(content)
                self.update_info_if_better(master_student_info, info)

        final_report = {
            "student_info": master_student_info,
            "question_1": {"file_name": "FileManager.java", "tasks": {}},
            "question_2": {"file_name": "TheaterBookingService.java", "tasks": {}},
        }

        # --- Step 2 & 3: Process Each Question ---
        for q_key in ["question_1", "question_2"]:
            config = QUESTION_CONFIG[q_key]
            fname_key = config["file_name"]
            original_class_name = Path(fname_key).stem
            
            if fname_key not in file_contents:
                print(f"  {fname_key} not found for {student_id}")
                continue
                
            student_content = file_contents[fname_key]
            solution_content = self.read_file(config["solution_path"])

            for task_id, task_config in config["tasks"].items():
                task_report = {
                    "implemented": False,
                    "compiles": False,
                    "compilation_error": None,
                }
                
                start_regex = task_config["start_regex"]
                
                # 1. Extract from Student
                student_match = self.get_method_body(student_content, start_regex)
                
                if student_match:
                    student_code_block = student_match[0]
                    task_report["implemented"] = self.check_implemented(student_code_block)
                else:
                    # Student deleted the method or modified signature? Fallback to solution code.
                    # We extract the method from the solution to use as "student code" (placeholder)
                    solution_match = self.get_method_body(solution_content, start_regex)
                    student_code_block = solution_match[0] if solution_match else ""
                
                # 2. Generate Task File
                new_class_name = f"{original_class_name}_{task_id}"
                
                task_file_content = self.create_task_file(
                    solution_content,
                    student_code_block,
                    start_regex,
                    master_student_info,
                    original_class_name,
                    new_class_name
                )
                
                # 3. Save and Compile
                task_filename = f"{new_class_name}.java"
                task_file_path = os.path.join(student_output_dir, task_filename)
                self.write_file(task_file_path, task_file_content)

                compiles, error = self.compile_file(task_file_path)
                task_report["compiles"] = compiles
                task_report["compilation_error"] = error

                # 4. Cleanup .class files
                for item in os.listdir(student_output_dir):
                    if item.startswith(new_class_name) and item.endswith(".class"):
                         try:
                            os.remove(os.path.join(student_output_dir, item))
                         except OSError:
                             pass

                final_report[q_key]["tasks"][task_id] = task_report

        # Save report
        report_file = os.path.join(student_output_dir, "evaluation_report.json")
        self.write_file(report_file, json.dumps(final_report, indent=2))

        print(f"  Completed processing for {student_id}")
        return final_report

    def process_all_students(self) -> Dict[str, Any]:
        print("Starting batch compilation and task file generation...")
        os.makedirs(self.output_dir, exist_ok=True)
        student_dirs = self.get_student_directories()

        if not student_dirs:
            print("No student directories found!")
            return {}
        print(f"Found {len(student_dirs)} student directories")

        results = {}
        for student_id in student_dirs:
            try:
                result = self.process_student(student_id)
                if result:
                    results[student_id] = result
            except Exception as e:
                print(f"  [FATAL ERROR] processing {student_id}: {str(e)}")
                import traceback
                traceback.print_exc()

        summary = self.create_summary_report(results)
        summary_file = os.path.join(self.output_dir, "batch_summary.json")
        self.write_file(summary_file, json.dumps(summary, indent=2))

        print(f"\nBatch processing complete! Processed {len(results)} students.")
        print(f"Results saved in: {self.output_dir}")
        self.cleanup()
        return results

    def create_summary_report(self, results: Dict[str, Any]) -> Dict[str, Any]:
        summary = {"total_students": len(results), "students": {}}
        for student_id, report in results.items():
            student_summary = {
                "name": report.get("student_info", {}).get("name", "Unknown"),
                "id_number": report.get("student_info", {}).get(
                    "id_number", student_id
                ),
                "q1_tasks_implemented": sum(
                    1
                    for t in report["question_1"]["tasks"].values()
                    if t["implemented"]
                ),
                "q1_tasks_compiled": sum(
                    1 for t in report["question_1"]["tasks"].values() if t["compiles"]
                ),
                "q2_tasks_implemented": sum(
                    1
                    for t in report["question_2"]["tasks"].values()
                    if t["implemented"]
                ),
                "q2_tasks_compiled": sum(
                    1 for t in report["question_2"]["tasks"].values() if t["compiles"]
                ),
            }
            summary["students"][student_id] = student_summary
        return summary

    def cleanup(self):
        try:
            shutil.rmtree(self.temp_dir)
        except:
            pass

def main():
    student_solutions_dir = "student_solutions"
    solution_base_dirs = ["question_1", "question_2"]
    output_dir = "task_files"

    for dir_path in solution_base_dirs:
        if not os.path.exists(os.path.join(os.getcwd(), dir_path)):
            print(os.path.join(os.getcwd(), dir_path))
            print(f"Error: Solution directory '{dir_path}' not found")
            return

    if not os.path.exists(student_solutions_dir):
        print(f"Error: Student solutions directory '{student_solutions_dir}' not found")
        return

    batch_processor = BatchCompiler(
        student_solutions_dir, solution_base_dirs, output_dir
    )

    try:
        results = batch_processor.process_all_students()
        if results:
            print(f"{'='*60}\n")
            print(f"Total Students Processed: {len(results)}")
            print(f"\nResults saved in: {output_dir}")
            print(f"{'='*60}\n")
    except Exception as e:
        print(f"Error during batch processing: {str(e)}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    main()
