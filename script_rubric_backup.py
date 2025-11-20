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

QUESTION_CONFIG = {
    "question_1": {
        "file_name": "FileManager.java",
        "solution_path": "question_1/FileManager.java",
        "tasks": {
            "task_1": {
                "extract_regex": r"(public\s+void\s+appendToFile\s*\(\s*String\s+data\s*\)\s*\{)([\s\S]*)(\n\s{2}\})"
            },
            "task_2": {
                "extract_regex": r"(public\s+void\s+deleteFromFile\s*\(\s*String\s+lineToDelete\s*\)\s*\{)([\s\S]*)(\n\s{2}\})"
            },
            "task_3": {
                "extract_regex": r"(public\s+void\s+displayFileContents\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{2}\})"
            },
            "task_4": {
                "extract_regex": r"(public\s+static\s+class\s+AppendThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{4}\})"
            },
            "task_5": {
                "extract_regex": r"(public\s+static\s+class\s+DeleteThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{4}\})"
            },
        },
    },
    "question_2": {
        "file_name": "TheaterBookingService.java",
        "solution_path": "question_2/TheaterBookingService.java",
        "tasks": {
            "task_1": {
                "extract_regex": r"(public\s+TheaterBookingService\s*\(\s*int\s+totalSeats\s*\)\s*\{)([\s\S]*)(\n\s{2}\})"
            },
            "task_2": {
                "extract_regex": r"(public\s+static\s+class\s+StudentBookingThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{4}\})"
            },
            "task_3": {
                "extract_regex": r"(public\s+static\s+class\s+StudentCancellationThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{4}\})"
            },
            "task_4": {
                "extract_regex": r"(public\s+static\s+class\s+BookingAgentThread[\s\S]*?public\s+void\s+run\s*\(\s*\)\s*\{)([\s\S]*)(\n\s{4}\})"
            },
        },
    },
}
# Regex to find and replace the header
HEADER_REGEX = r"/\*\*[\s\S]*?\*/"


class BatchCompiler:
    def __init__(
        self, student_solutions_dir: str, solution_base_dirs: List[str], output_dir: str
    ):
        self.student_solutions_dir = student_solutions_dir
        self.solution_base_dirs = (
            solution_base_dirs  # e.g., ["question_1", "question_2"]
        )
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
        fm_base_str = "FileManager"
        tbs_base_str = "TheaterBookingService"

        if not os.path.isdir(student_path):
            print(f"  [Error] Student directory not found: {student_path}")
            return files_found

        try:
            for file_name in os.listdir(student_path):
                if not file_name.endswith(".java"):
                    continue

                full_file_path = os.path.join(student_path, file_name)
                if fm_base_str in file_name and fm_key not in files_found:
                    files_found[fm_key] = full_file_path
                if tbs_base_str in file_name and tbs_key not in files_found:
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

        # Regex Explanation:
        # Key:\s* -> Match the key (e.g., "Name:") and optional whitespace
        # ([^*\r\n]*)   -> Capture any char that is NOT a '*', '\r', or '\n' (Stop at next field or newline)
        
        name_match = re.search(r"Name:\s*([^*\r\n]*)", content)
        id_match = re.search(r"ID Number:\s*([^*\r\n]*)", content)
        lab_match = re.search(r"Lab Number:\s*([^*\r\n]*)", content)
        system_match = re.search(r"System Number:\s*([^*\r\n]*)", content)

        # Only update if the match exists AND contains non-whitespace characters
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

    def extract_task_code(self, content: str, regex: str) -> Optional[str]:
        match = re.search(regex, content, re.DOTALL)
        if match:
            return match.group(2)
        return None

    def check_implemented(self, code: Optional[str]) -> bool:
        if not code:
            return False
        no_single_comments = re.sub(r"//.*", "", code)
        no_multi_comments = re.sub(r"/\*[\s\S]*?\*/", "", no_single_comments)
        return len(no_multi_comments.strip()) > 5

    def create_task_file(
        self,
        solution_content: str,
        student_code: str,
        task_regex: str,
        student_info: Dict[str, str],
        original_class_name: str,
        new_class_name: str
    ) -> str:
        """Create a complete Java file with replaced header, implementation, and class names"""

        # 1. Generate the header
        header_comment = self.format_student_header(student_info)

        # 2. Replace ONLY the FIRST header in the file (using count=1)
        #    This preserves the method javadocs.
        content_with_header = re.sub(
            HEADER_REGEX, header_comment, solution_content, count=1, flags=re.DOTALL
        )
        
        # 3. Replace the task implementation
        match = re.search(task_regex, content_with_header, re.DOTALL)
        if not match:
            print(f"  [Error] Task regex failed to match in solution template. Skipping task.")
            # Even if implementation injection fails, we proceed to renaming
            final_content = content_with_header
        else:
            # Reconstruct the file with the student's code injected
            final_content = (
                content_with_header[: match.start(2)]
                + student_code
                + content_with_header[match.end(2) :]
            )

        # 4. Rename the Class and Constructor globally
        #    We replace all occurrences of the class name to ensure constructors and 
        #    type references in helper classes/methods are consistent.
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
        master_student_info = {
            "name": "Not Provided",
            "id_number": "Not Provided",
            "lab_number": "Not Provided",
            "system_number": "Not Provided",
        }
        
        file_contents = {} 
        q1_config = QUESTION_CONFIG["question_1"]
        q1_fname_key = q1_config["file_name"]
        
        if q1_fname_key in student_files:
            content = self.read_file(student_files[q1_fname_key])
            file_contents[q1_fname_key] = content
            info = self.extract_student_info(content)
            self.update_info_if_better(master_student_info, info)

        q2_config = QUESTION_CONFIG["question_2"]
        q2_fname_key = q2_config["file_name"]

        if q2_fname_key in student_files:
            content = self.read_file(student_files[q2_fname_key])
            file_contents[q2_fname_key] = content
            info = self.extract_student_info(content)
            self.update_info_if_better(master_student_info, info)
            
        final_report = {
            "student_info": master_student_info,
            "question_1": {"file_name": "FileManager.java", "tasks": {}},
            "question_2": {"file_name": "TheaterBookingService.java", "tasks": {}},
        }

        # --- STEP 2: Process Question 1 (FileManager) ---
        if q1_fname_key in file_contents:
            student_content = file_contents[q1_fname_key]
            solution_content = self.read_file(q1_config["solution_path"])
            original_class_name = Path(q1_fname_key).stem # "FileManager"

            for task_id, task_config in q1_config["tasks"].items():
                task_report = {
                    "implemented": False,
                    "compiles": False,
                    "compilation_error": None,
                }
                task_regex = task_config["extract_regex"]
                student_code = self.extract_task_code(student_content, task_regex)
                task_report["implemented"] = self.check_implemented(student_code)

                # Determine the new class name for this task
                new_class_name = f"{original_class_name}_{task_id}"

                if student_code is None:
                    student_code = self.extract_task_code(solution_content, task_regex) or ""

                # Generate file content with RENAMED class
                task_file_content = self.create_task_file(
                    solution_content,
                    student_code,
                    task_regex,
                    master_student_info,
                    original_class_name,
                    new_class_name
                )

                # Save directly with the new task-specific filename
                task_filename = f"{new_class_name}.java"
                task_file_path = os.path.join(student_output_dir, task_filename)
                self.write_file(task_file_path, task_file_content)

                # Compile
                compiles, error = self.compile_file(task_file_path)
                task_report["compiles"] = compiles
                task_report["compilation_error"] = error

                # Clean up .class files
                for item in os.listdir(student_output_dir):
                    if item.startswith(new_class_name) and item.endswith(".class"):
                         try:
                            os.remove(os.path.join(student_output_dir, item))
                         except OSError:
                             pass

                final_report["question_1"]["tasks"][task_id] = task_report
        else:
            print(f"  {q1_fname_key} not found for {student_id}")

        # --- STEP 3: Process Question 2 (TheaterBookingService) ---
        if q2_fname_key in file_contents:
            student_content = file_contents[q2_fname_key]
            solution_content = self.read_file(q2_config["solution_path"])
            original_class_name = Path(q2_fname_key).stem # "TheaterBookingService"

            for task_id, task_config in q2_config["tasks"].items():
                task_report = {
                    "implemented": False,
                    "compiles": False,
                    "compilation_error": None,
                }
                task_regex = task_config["extract_regex"]
                student_code = self.extract_task_code(student_content, task_regex)
                task_report["implemented"] = self.check_implemented(student_code)

                # Determine new class name
                new_class_name = f"{original_class_name}_{task_id}"

                if student_code is None:
                    student_code = self.extract_task_code(solution_content, task_regex) or ""

                # Generate file content with RENAMED class
                task_file_content = self.create_task_file(
                    solution_content,
                    student_code,
                    task_regex,
                    master_student_info,
                    original_class_name,
                    new_class_name
                )

                # Save directly with new filename
                task_filename = f"{new_class_name}.java"
                task_file_path = os.path.join(student_output_dir, task_filename)
                self.write_file(task_file_path, task_file_content)

                # Compile
                compiles, error = self.compile_file(task_file_path)
                task_report["compiles"] = compiles
                task_report["compilation_error"] = error

                # Clean up .class files
                for item in os.listdir(student_output_dir):
                    if item.startswith(new_class_name) and item.endswith(".class"):
                         try:
                            os.remove(os.path.join(student_output_dir, item))
                         except OSError:
                             pass

                final_report["question_2"]["tasks"][task_id] = task_report
        else:
            print(f"  {q2_fname_key} not found for {student_id}")

        # Save evaluation report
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
