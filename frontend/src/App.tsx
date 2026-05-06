import { useEffect, useMemo, useState } from 'react';

type WarehouseTask = {
  WarehouseTask: string;
  WarehouseNumber: string;
  SourceStorageBin: string;
  DestinationStorageBin: string;
  distanceToBin: number;
  urgency: number;
  priorityScore?: number;
};

const demoTasks: WarehouseTask[] = [
  {
    WarehouseTask: 'WT-001',
    WarehouseNumber: '1710',
    SourceStorageBin: 'SRC-001',
    DestinationStorageBin: 'DST-010',
    distanceToBin: 8.5,
    urgency: 7,
  },
  {
    WarehouseTask: 'WT-002',
    WarehouseNumber: '1710',
    SourceStorageBin: 'SRC-005',
    DestinationStorageBin: 'DST-015',
    distanceToBin: 3.2,
    urgency: 4,
  },
  {
    WarehouseTask: 'WT-003',
    WarehouseNumber: '1710',
    SourceStorageBin: 'SRC-020',
    DestinationStorageBin: 'DST-110',
    distanceToBin: 1.8,
    urgency: 8.5,
  },
  {
    WarehouseTask: 'WT-004',
    WarehouseNumber: '1710',
    SourceStorageBin: 'SRC-041',
    DestinationStorageBin: 'DST-023',
    distanceToBin: 12.7,
    urgency: 9,
  },
  {
    WarehouseTask: 'WT-005',
    WarehouseNumber: '1710',
    SourceStorageBin: 'SRC-009',
    DestinationStorageBin: 'DST-044',
    distanceToBin: 5.1,
    urgency: 5.5,
  },
];

function formatNumber(value: number | undefined) {
  if (typeof value !== 'number' || Number.isNaN(value)) {
    return '—';
  }

  return new Intl.NumberFormat('en-US', {
    maximumFractionDigits: 4,
  }).format(value);
}

function formatShort(value: number | undefined) {
  if (typeof value !== 'number' || Number.isNaN(value)) {
    return '—';
  }

  return new Intl.NumberFormat('en-US', {
    maximumFractionDigits: 2,
  }).format(value);
}

export default function App() {
  const [payload, setPayload] = useState('');
  const [result, setResult] = useState<WarehouseTask[]>([]);
  const [status, setStatus] = useState('Load the demo queue or paste your own JSON payload.');
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    setPayload(JSON.stringify(demoTasks, null, 2));
  }, []);

  const metrics = useMemo(() => {
    const tasks = result.length > 0 ? result : demoTasks;
    const topScore = tasks.reduce((max, task) => Math.max(max, task.priorityScore ?? 0), 0);
    const averageUrgency = tasks.reduce((sum, task) => sum + task.urgency, 0) / tasks.length;
    const closestTask = tasks.reduce(
      (closest, task) => (task.distanceToBin < closest.distanceToBin ? task : closest),
      tasks[0],
    );

    return [
      { label: 'Tasks in queue', value: String(tasks.length) },
      { label: 'Top priority score', value: formatNumber(topScore) },
      { label: 'Average urgency', value: formatShort(averageUrgency) },
      { label: 'Closest task', value: closestTask.WarehouseTask },
    ];
  }, [result]);

  async function handleOptimize() {
    setIsLoading(true);
    setStatus('Validating payload and sending optimization request...');

    try {
      const parsedPayload = JSON.parse(payload) as unknown;

      if (!Array.isArray(parsedPayload)) {
        throw new Error('Payload must be a JSON array of warehouse tasks.');
      }

      const response = await fetch('/api/v1/optimized-queue', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(parsedPayload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Request failed with HTTP ${response.status}: ${errorText}`);
      }

      const tasks = (await response.json()) as WarehouseTask[];
      setResult(tasks);
      setStatus(`Optimized ${tasks.length} tasks and ranked the queue by priority score.`);
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Unknown request error.';
      setStatus(message);
      setResult([]);
    } finally {
      setIsLoading(false);
    }
  }

  function loadDemo() {
    setPayload(JSON.stringify(demoTasks, null, 2));
    setResult([]);
    setStatus('Demo queue loaded.');
  }

  const tableRows = result.length > 0 ? result : [];

  return (
    <div className="app-shell">
      <div className="ambient ambient-one" />
      <div className="ambient ambient-two" />

      <main className="layout">
        <section className="hero-card">
          <div className="eyebrow">Pulse EWM Optimizer</div>
          <h1>Prioritize warehouse work with a focused task orchestration UI.</h1>
          <p className="hero-copy">
            Paste a task array, call the optimizer, and inspect the resulting queue with a layout designed for
            warehouse planners instead of a generic form page.
          </p>

          <div className="hero-pills">
            <span>Spring Boot API</span>
            <span>React + Vite</span>
            <span>Priority scoring</span>
          </div>

          <div className="metrics-grid">
            {metrics.map((metric) => (
              <article className="metric-card" key={metric.label}>
                <div className="metric-label">{metric.label}</div>
                <div className="metric-value">{metric.value}</div>
              </article>
            ))}
          </div>
        </section>

        <section className="workspace">
          <div className="panel">
            <div className="panel-heading">
              <div>
                <div className="panel-kicker">Input queue</div>
                <h2>Warehouse task payload</h2>
              </div>
              <div className="endpoint-chip">POST /api/v1/optimized-queue</div>
            </div>

            <textarea
              aria-label="Warehouse task payload"
              spellCheck={false}
              value={payload}
              onChange={(event) => setPayload(event.target.value)}
            />

            <div className="button-row">
              <button className="secondary-button" type="button" onClick={loadDemo} disabled={isLoading}>
                Load demo data
              </button>
              <button className="primary-button" type="button" onClick={handleOptimize} disabled={isLoading}>
                {isLoading ? 'Optimizing...' : 'Optimize queue'}
              </button>
            </div>

            <div className="status-line" role="status" aria-live="polite">
              {status}
            </div>
          </div>

          <div className="panel results-panel">
            <div className="panel-heading">
              <div>
                <div className="panel-kicker">Output queue</div>
                <h2>Optimized results</h2>
              </div>
              <div className="panel-note">Sorted by computed priority score</div>
            </div>

            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Task</th>
                    <th>Warehouse</th>
                    <th>Source</th>
                    <th>Destination</th>
                    <th>Distance</th>
                    <th>Urgency</th>
                    <th>Priority score</th>
                  </tr>
                </thead>
                <tbody>
                  {tableRows.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="empty-state">
                        No results yet. Load the demo queue or run a custom optimization.
                      </td>
                    </tr>
                  ) : (
                    tableRows.map((task, index) => (
                      <tr key={task.WarehouseTask}>
                        <td>{index + 1}</td>
                        <td>{task.WarehouseTask}</td>
                        <td>{task.WarehouseNumber}</td>
                        <td>{task.SourceStorageBin}</td>
                        <td>{task.DestinationStorageBin}</td>
                        <td>{formatShort(task.distanceToBin)}</td>
                        <td>{formatShort(task.urgency)}</td>
                        <td>{formatNumber(task.priorityScore)}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}