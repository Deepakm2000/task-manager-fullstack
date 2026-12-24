const STATUS_OPTIONS = [
  { value: 'TODO', label: 'To do' },
  { value: 'IN_PROGRESS', label: 'In progress' },
  { value: 'DONE', label: 'Done' },
];

export default function TaskCard({ task, onStatusChange, onDelete, canDelete }) {
  const isOverdue = task.dueDate && task.status !== 'DONE'
    && new Date(task.dueDate) < new Date(new Date().toDateString());

  return (
    <div className="task-card">
      <div className="task-title">{task.title}</div>
      {task.description && <p className="task-desc">{task.description}</p>}

      <div className="task-meta">
        <span>👤 {task.assigneeName ?? 'Unassigned'}</span>
        {task.dueDate && (
          <span className={isOverdue ? 'overdue' : ''}>📅 {task.dueDate}</span>
        )}
      </div>

      <div className="task-actions">
        <select value={task.status} onChange={(e) => onStatusChange(task, e.target.value)}>
          {STATUS_OPTIONS.map((s) => (
            <option key={s.value} value={s.value}>{s.label}</option>
          ))}
        </select>
        {canDelete && (
          <button className="btn-danger" onClick={() => onDelete(task)}>Delete</button>
        )}
      </div>
    </div>
  );
}