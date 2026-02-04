interface Props {
    label: string;
    onClick: (id?: string) => void; // Modify onClick to accept an optional id
    id?: string;
    disabled?: boolean;
}

function Button({ label, onClick, id, disabled }: Props) {
    return (
        <button className="btn btn-outline-primary" id={id} onClick={() => onClick(id)} disabled={disabled}>
            {label}
        </button>
    );
}

export default Button;
