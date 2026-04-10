interface Props {
  readonly label: string;
  readonly onClick: (id?: string) => void;
  readonly id?: string;
  readonly disabled?: boolean;
}

function Button({ label, onClick, id, disabled }: Props) {
  return (
    <button
      className="btn btn-outline-primary"
      id={id}
      onClick={() => onClick(id)}
      disabled={disabled}
    >
      {label}
    </button>
  );
}

export default Button;
