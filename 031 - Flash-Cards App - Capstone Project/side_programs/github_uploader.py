import subprocess
import os

repo_path = "/home/oem/Dokumente/Git/100_Days_of_Python_Code/031 - Flash-Cards App - Capstone Project"
env_path = "/home/oem/Dokumente/_Python/100_Days/031/v.0.6.0/side_programs/.env"


def load_env():
    config = {}
    if os.path.exists(env_path):
        with open(env_path, "r") as f:
            for line in f:
                if "=" in line:
                    key, value = line.strip().split("=", 1)
                    config[key] = value
    return config


def run_git(args, cwd=repo_path):
    result = subprocess.run(["git"] + args, cwd=cwd, capture_output=True, text=True)
    if result.returncode != 0:
        print(f"Error: {result.stderr}")
    else:
        print(result.stdout)
    return result.returncode


def main():
    config = load_env()
    username = config.get("GITHUB_USERNAME")
    token = config.get("GITHUB_TOKEN")

    if not username or not token:
        print("Error: Credentials missing in .env file")
        return

    remote_url = f"https://{username}:{token}@github.com/{username}/031_-_Flash-Cards-App_-_Capstone_Project.git"

    print("--- Preparing Repository ---")
    run_git(["remote", "set-url", "origin", remote_url])
    run_git(["branch", "-M", "main"])

    print("--- Pushing to GitHub ---")
    run_git(["push", "-u", "origin", "main"])


if __name__ == "__main__":
    main()
