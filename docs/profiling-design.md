Purpose:
-
- Collect real performance data from AWS Lambda for the estimator
- Measure cold starts, which Wang et al. (2024) removed from their experiments
- Provide profiles for both the original and cold-start-aware models

Benchmark Functions (Java):
-
- CPU: cpu-pi, cpu-fibonacci, cpu-keygen
- Disk I/O: io-disk (writes and reads a file in /tmp)
- Network: net-s3-download, net-s3-upload
- Same three types as in the paper, 6 functions instead of 22 to save credit

Memory Sizes:
-
- 192, 512, 1024, 1536 and 2048 MB
- 128 MB skipped, as in the paper (some functions may fail)

Profiling Workflow (Step Functions):
-
- 1 - Take a list of functions and memory sizes
- 2 - Change the function's memory (this forces the next call to be a cold start)
- 3 - Call the function once cold, then 20 times warm
- 4 - Repeat 5 times for each memory size
- 5 - Collector Lambda reads Duration and Init Duration from CloudWatch logs
- 6 - Collector saves the averages as a profile in S3

Experiment Scenarios:
-
- Rare calls: one call every 10-15 minutes (mostly cold starts)
- Frequent calls: calls back to back (mostly warm)
- Parallel calls: 10 calls at the same time
- Each scenario repeated 2-3 times
- Also measure the delay between two functions in Step Functions (70 ms in the paper)

Profile Format (draft, to be agreed with the team):
-
```json
{
  "functionName": "cpu-pi",
  "type": "CPU",
  "memoryMB": 1024,
  "scenario": "frequent",
  "avgWarmDurationMs": 254.3,
  "avgColdDurationMs": 301.8,
  "avgInitDurationMs": 612.4,
  "coldStartRate": 0.0
}
```
- Each profile is saved as a separate JSON file in S3, grouped by function and memory size

How the Profiles Are Used:
-
- Original model uses warm duration only, as in the paper
- Cold-start-aware model adds cold-start time based on the cold-start rate
- Both models plug into EASW, so we can compare them

Planned Technologies:
-
- AWS Lambda (Java 17), Step Functions, CloudWatch Logs, S3
- Deployed with AWS SAM in our Learner Lab account
