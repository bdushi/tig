import Home from 'Frontend/generated/al/bruno/tig/domain/Home';
import {useEffect, useState} from 'react';
import {HomeService} from "Frontend/generated/endpoints";
export default function HomeView() {
    const [home, setHome] = useState<Home | null | undefined>();
    useEffect(() => {
        HomeService
            .findHomeByVersion(1)
            .then(setHome);
    }, [])
    return (
        <div style={{ textAlign: 'center', padding: '20px', border: '1px solid #ccc', borderRadius: '8px' }}>
            <h1 style={{ color: '#333', marginBottom: '15px' }}>{home?.title}</h1>
            <p style={{ color: '#666', lineHeight: '1.6', fontSize: '16px' }} dangerouslySetInnerHTML={{ __html: home?.description }} />
        </div>
    );
}
