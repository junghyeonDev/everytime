const unscrap = (articleIndex) => {
    if (!confirm(`스크랩을 취소하시겠습니까?`)) {
        return;
    }
    const unscrapXhr = new XMLHttpRequest();
    const unscrapFormData = new FormData();
    unscrapFormData.append('articleIndex', articleIndex);
    unscrapXhr.open('POST', '/bbs/unscrap');
    unscrapXhr.onreadystatechange = () => {
        if (unscrapXhr.readyState === XMLHttpRequest.DONE) {
            if (unscrapXhr.status >= 200 && unscrapXhr.status < 300) {
                const scrapResponse = JSON.parse(unscrapXhr.responseText);
                switch (scrapResponse['result']) {
                    case 'NOT_FOUND':
                        alert('존재하지 않는 스크랩입니다.');
                        break;
                    case 'NOT_LOGIN':
                        alert('로그인이 필요한 서비스입니다.');
                        break;
                    case 'SUCCESS':
                        alert('스크랩을 취소했습니다.');
                        window.document.body.querySelectorAll('[rel=article-index]').forEach(x => {
                            if(x.innerText === `${articleIndex}`) {
                                x.parentNode.parentNode.remove();
                            }
                        });
                        break;
                    default:
                        alert('알 수 없는 이유로 스크랩을 취소하지 못했습니다.');
                        break;
                }
            } else {
                alert('서버와 통신하지 못했습니다.\n\n잠시 후 다시 시도해주세요.');
            }
        }
    };
    unscrapXhr.send(unscrapFormData);
};

window.document.body.querySelectorAll('body > .main > .content > .article-container > .article > .info > .like').forEach(x => {
    let spanEl = window.document.createElement('span');
    spanEl.classList.add('unscrap-button');
    spanEl.innerText = '스크랩 취소';
    spanEl.addEventListener('click', e => {
        e.preventDefault();
        unscrap(parseInt(x.parentNode.querySelector('[rel=article-index]').innerText));
    });
    x.before(spanEl);
});