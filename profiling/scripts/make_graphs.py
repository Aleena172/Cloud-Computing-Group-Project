import json
import glob
import os
import matplotlib.pyplot as plt

PROFILES_FOLDER = "results/profiles"
GRAPHS_FOLDER = "results/graphs"
SCENARIO = "frequent"

# read all profiles into a dictionary
data = {}
for path in glob.glob(PROFILES_FOLDER + "/*/*/" + SCENARIO + ".json"):
    with open(path) as f:
        profile = json.load(f)
    name = profile["functionName"]
    memory = profile["memoryMB"]
    if name not in data:
        data[name] = {}
    data[name][memory] = profile

if len(data) == 0:
    print("No profiles found in " + PROFILES_FOLDER)
    exit()

os.makedirs(GRAPHS_FOLDER, exist_ok=True)
functions = sorted(data.keys())


# Graph 1: warm duration for each memory size
plt.figure(figsize=(8, 5))
for name in functions:
    memories = sorted(data[name].keys())
    times = [data[name][m]["avgWarmDurationMs"] for m in memories]
    plt.plot(memories, times, marker="o", label=name)

plt.yscale("log")
plt.xlabel("Memory (MB)")
plt.ylabel("Average warm duration (ms, log scale)")
plt.title("Warm execution time vs memory")
plt.grid(True, which="both", alpha=0.3)
plt.legend()
plt.tight_layout()
plt.savefig(GRAPHS_FOLDER + "/warm_duration_vs_memory.png", dpi=150)
plt.close()


# Graph 2: how many times slower a cold call is than a warm call
# cold call = init duration + cold duration
plt.figure(figsize=(8, 5))
for name in functions:
    memories = sorted(data[name].keys())
    ratios = []
    for m in memories:
        p = data[name][m]
        cold_total = p["avgInitDurationMs"] + p["avgColdDurationMs"]
        ratios.append(cold_total / p["avgWarmDurationMs"])
    plt.plot(memories, ratios, marker="o", label=name)

plt.xlabel("Memory (MB)")
plt.ylabel("Cold call time / warm call time")
plt.title("How much slower a cold start is")
plt.grid(True, alpha=0.3)
plt.legend()
plt.tight_layout()
plt.savefig(GRAPHS_FOLDER + "/cold_start_penalty.png", dpi=150)
plt.close()


# Graph 3: where the cold start time goes, at 1024 MB
memory = 1024
names = [n for n in functions if memory in data[n]]
warm = [data[n][memory]["avgWarmDurationMs"] for n in names]
extra_run = [data[n][memory]["avgColdDurationMs"] - data[n][memory]["avgWarmDurationMs"] for n in names]
init = [data[n][memory]["avgInitDurationMs"] for n in names]

plt.figure(figsize=(9, 5))
plt.bar(names, warm, label="Warm duration")
bottom = warm
plt.bar(names, extra_run, bottom=bottom, label="Extra run time on a cold call")
bottom = [warm[i] + extra_run[i] for i in range(len(names))]
plt.bar(names, init, bottom=bottom, label="Init duration")

plt.ylabel("Time (ms)")
plt.title("Parts of a cold call at " + str(memory) + " MB")
plt.xticks(rotation=20)
plt.legend()
plt.tight_layout()
plt.savefig(GRAPHS_FOLDER + "/cold_call_breakdown_1024.png", dpi=150)
plt.close()


# Table: save the numbers as a CSV file, to use in the report
with open(GRAPHS_FOLDER + "/summary.csv", "w") as f:
    f.write("function,memoryMB,avgWarmMs,avgColdMs,avgInitMs,coldTotal/warm\n")
    for name in functions:
        for m in sorted(data[name].keys()):
            p = data[name][m]
            cold_total = p["avgInitDurationMs"] + p["avgColdDurationMs"]
            ratio = cold_total / p["avgWarmDurationMs"]
            f.write(name + "," + str(m) + "," + str(p["avgWarmDurationMs"]) + ","
                    + str(p["avgColdDurationMs"]) + "," + str(p["avgInitDurationMs"]) + ","
                    + str(round(ratio, 2)) + "\n")

print("Graphs saved in " + GRAPHS_FOLDER)